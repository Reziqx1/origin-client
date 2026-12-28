// Debug-only R-19 probe: a PIE executable packed as libR19Probe.so in nativeLibraryDir.
// Verifies exec from lib/, basic file IO, and PTY + child exec under targetSdk 37.
#include <errno.h>
#include <fcntl.h>
#include <limits.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/ioctl.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <termios.h>
#include <unistd.h>

#ifndef TIOCSPTLCK
#define TIOCSPTLCK 0x40045431
#endif
#ifndef TIOCGPTN
#define TIOCGPTN 0x80045430
#endif

static void report_self(void) {
    char exe[PATH_MAX];
    ssize_t n = readlink("/proc/self/exe", exe, sizeof(exe) - 1);
    if (n > 0) {
        exe[n] = '\0';
        printf("SELF_EXE=%s\n", exe);
    } else {
        printf("SELF_EXE_ERR=%d\n", errno);
    }
    char ctx[256];
    int fd = open("/proc/self/attr/current", O_RDONLY);
    if (fd >= 0) {
        ssize_t r = read(fd, ctx, sizeof(ctx) - 1);
        close(fd);
        if (r > 0) {
            while (r > 0 && (ctx[r - 1] == '\n' || ctx[r - 1] == '\0')) r--;
            ctx[r] = '\0';
            printf("SELINUX=%s\n", ctx);
        }
    }
    printf("UID=%d EUID=%d PID=%d\n", getuid(), geteuid(), getpid());
    fflush(stdout);
}

static int test_file_io(const char *path) {
    if (!path) {
        printf("FILE_IO=skipped\n");
        return 1;
    }
    int fd = open(path, O_CREAT | O_TRUNC | O_RDWR, 0600);
    if (fd < 0) {
        printf("FILE_IO_OPEN_ERR=%d (%s)\n", errno, strerror(errno));
        return 1;
    }
    const char *msg = "R19_FILE_IO_OK\n";
    ssize_t w = write(fd, msg, strlen(msg));
    lseek(fd, 0, SEEK_SET);
    char buf[64] = {0};
    ssize_t r = read(fd, buf, sizeof(buf) - 1);
    close(fd);
    printf("FILE_IO_WRITE=%zd READ=%zd CONTENT=%s", w, r, r > 0 ? buf : "(none)\n");
    if (r > 0 && buf[r - 1] != '\n') printf("\n");
    return (w == (ssize_t)strlen(msg) && r == w) ? 0 : 1;
}

static int test_pty(void) {
    int master = open("/dev/ptmx", O_RDWR | O_NOCTTY);
    if (master < 0) {
        printf("PTY_PTMX_ERR=%d (%s)\n", errno, strerror(errno));
        return 1;
    }
    int unlock = 0;
    if (ioctl(master, TIOCSPTLCK, &unlock) != 0) {
        printf("PTY_UNLOCK_ERR=%d (%s)\n", errno, strerror(errno));
        close(master);
        return 1;
    }
    int ptn = -1;
    if (ioctl(master, TIOCGPTN, &ptn) != 0) {
        printf("PTY_PTN_ERR=%d (%s)\n", errno, strerror(errno));
        close(master);
        return 1;
    }
    char slave_path[64];
    snprintf(slave_path, sizeof(slave_path), "/dev/pts/%d", ptn);
    int slave = open(slave_path, O_RDWR | O_NOCTTY);
    if (slave < 0) {
        printf("PTY_SLAVE_ERR=%d (%s)\n", errno, strerror(errno));
        close(master);
        return 1;
    }
    pid_t pid = fork();
    if (pid == 0) {
        setsid();
        ioctl(slave, TIOCSCTTY, 0);
        dup2(slave, STDIN_FILENO);
        dup2(slave, STDOUT_FILENO);
        dup2(slave, STDERR_FILENO);
        close(master);
        close(slave);
        execl("/system/bin/sh", "sh", "-c", "echo PTY_CHILD_OK; id -u", (char *)NULL);
        _exit(127);
    }
    close(slave);
    if (pid < 0) {
        printf("PTY_FORK_ERR=%d (%s)\n", errno, strerror(errno));
        close(master);
        return 1;
    }
    char out[512];
    size_t used = 0;
    while (used < sizeof(out) - 1) {
        ssize_t r = read(master, out + used, sizeof(out) - 1 - used);
        if (r > 0) {
            used += (size_t)r;
            continue;
        }
        if (r < 0 && errno == EINTR) continue;
        break;
    }
    close(master);
    int status = 0;
    waitpid(pid, &status, 0);
    out[used] = '\0';
    for (size_t i = 0; i < used; i++) {
        if (out[i] == '\r') out[i] = ' ';
    }
    printf("PTY_PTN=%d PTY_READ=%zu PTY_OUTPUT=%s", ptn, used, used ? out : "(empty)\n");
    if (used && out[used - 1] != '\n') printf("\n");
    printf("PTY_CHILD_EXIT=%d\n", WIFEXITED(status) ? WEXITSTATUS(status) : -1);
    return used > 0 ? 0 : 1;
}

int main(int argc, char **argv) {
    setvbuf(stdout, NULL, _IONBF, 0);
    printf("R19_PROBE_START\n");
    report_self();
    int rc = 0;
    rc |= test_file_io(argc > 1 ? argv[1] : NULL);
    rc |= test_pty();
    printf("R19_PROBE_DONE rc=%d\n", rc);
    return rc;
}
