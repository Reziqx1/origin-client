#!/usr/bin/env bash
# If invoked by a different shell or missing shebang interpreter, auto-detect and switch to bash
if [ -z "${BASH_VERSION:-}" ]; then
    if [ -n "${PREFIX:-}" ] && [ -x "$PREFIX/bin/bash" ]; then
        exec "$PREFIX/bin/bash" "$0" "$@"
    elif command -v bash >/dev/null 2>&1; then
        exec bash "$0" "$@"
    fi
fi

# ==============================================================================
# Origin Client Projects Restorer
# ==============================================================================
set -euo pipefail

PREFIX_DIR="${PREFIX:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)}"
HOME_DIR="${HOME:-$(dirname "$PREFIX_DIR")/home}"
TMP_ROOT="${TMPDIR:-${PREFIX_DIR}/tmp}"
mkdir -p "$TMP_ROOT"

TIMESTAMP="$(date +"%Y-%m-%d-%H-%M-%S")"
INPUT_ZIP="${1:-}"
CONFLICT_STRATEGY="${2:-bak}" # "bak" (move existing to .bak.<timestamp>) or "overwrite"
CUSTOM_RESTORE_DIR="${3:-}"

echo "================================================"
echo "       Origin Client Projects Restorer          "
echo "================================================"
echo "Input Archive     : ${INPUT_ZIP:-<none>}"
echo "Conflict Strategy : $CONFLICT_STRATEGY (bak / overwrite)"
echo "Temp Dir          : $TMP_ROOT"
if [ -n "$CUSTOM_RESTORE_DIR" ]; then
    echo "Custom Root Dir   : $CUSTOM_RESTORE_DIR"
fi
echo "================================================"

if [ -z "$INPUT_ZIP" ]; then
    echo "❌ Error: No backup archive specified."
    echo "Usage: restore_projects <path-to-zip> [bak|overwrite] [custom_restore_dir]"
    exit 1
fi

if [ ! -f "$INPUT_ZIP" ]; then
    echo "❌ Error: Backup archive not found at '$INPUT_ZIP'!"
    exit 1
fi

STAGE_DIR="${TMP_ROOT}/originclient_restore_stage_${TIMESTAMP}_$$"
rm -rf "$STAGE_DIR"
mkdir -p "$STAGE_DIR"

# 1. Pre-validation: Test archive integrity
echo "[1/4] Verifying archive integrity..."
if ! unzip -t -q "$INPUT_ZIP" >/dev/null 2>&1; then
    echo "❌ Error: Invalid or corrupted zip archive!"
    rm -rf "$STAGE_DIR"
    exit 1
fi
echo "      ✅ Archive integrity verified."

# 2. Extract manifest
echo "[2/4] Reading project manifest..."
unzip -q "$INPUT_ZIP" "antigem_project_manifest.json" -d "$STAGE_DIR" 2>/dev/null || true
MANIFEST_FILE="$STAGE_DIR/antigem_project_manifest.json"

if [ ! -f "$MANIFEST_FILE" ]; then
    echo "⚠️ Warning: 'antigem_project_manifest.json' not found in archive. Attempting direct folder extraction..."
    # Fallback for standard zip archive without manifest
    TARGET_DIR="${CUSTOM_RESTORE_DIR:-${HOME_DIR}/restored_project_${TIMESTAMP}}"
    if [ -d "$TARGET_DIR" ] && [ "$CONFLICT_STRATEGY" = "bak" ]; then
        mv "$TARGET_DIR" "${TARGET_DIR}.bak.${TIMESTAMP}"
    fi
    mkdir -p "$TARGET_DIR"
    unzip -o -q "$INPUT_ZIP" -d "$TARGET_DIR"
    echo "RESTORED_PROJECT:${TARGET_DIR}:$(basename "$TARGET_DIR")"
    echo "🎉 Direct Extraction Complete to $TARGET_DIR"
    rm -rf "$STAGE_DIR"
    exit 0
fi

# 3. Extract entire archive to stage directory for controlled placement
echo "[3/4] Extracting project archive contents..."
unzip -o -q "$INPUT_ZIP" -d "$STAGE_DIR"

# 4. Restore each project to its designated directory
echo "[4/4] Restoring project workspaces..."

canon_path() {
    local p="$1"
    if command -v realpath >/dev/null 2>&1; then
        realpath -m -- "$p" 2>/dev/null && return 0
    fi
    case "$p" in
        /*) ;;
        *) p="$PWD/$p" ;;
    esac
    awk -v p="$p" 'BEGIN {
        n = split(p, a, "/");
        k = 0;
        for (i = 1; i <= n; i++) {
            if (a[i] == "" || a[i] == ".") continue;
            if (a[i] == "..") { if (k > 0) k--; continue; }
            stack[++k] = a[i];
        }
        out = "";
        for (i = 1; i <= k; i++) out = out "/" stack[i];
        print (out == "" ? "/" : out);
    }'
}

# Escape types for awk: basic JSON string escapes; \uXXXX decodes ASCII (other code points become '?')
parse_manifest() {
    awk '
    function trim(s) {
        sub(/^[ \t\r\n]+/, "", s)
        sub(/[ \t\r\n]+$/, "", s)
        return s
    }
    function unesc(s,    out, i, n, c, nc, hex, code, k) {
        out = ""
        n = length(s)
        for (i = 1; i <= n; i++) {
            c = substr(s, i, 1)
            if (c == "\\" && i < n) {
                i++
                nc = substr(s, i, 1)
                if (nc == "n") out = out "\n"
                else if (nc == "t") out = out "\t"
                else if (nc == "r") out = out "\r"
                else if (nc == "b") out = out "\b"
                else if (nc == "f") out = out "\f"
                else if (nc == "u") {
                    hex = tolower(substr(s, i + 1, 4))
                    i += 4
                    code = 0
                    for (k = 1; k <= 4; k++) {
                        code = code * 16 + index("0123456789abcdef", substr(hex, k, 1)) - 1
                    }
                    if (code >= 32 && code < 127) out = out sprintf("%c", code)
                    else out = out "?"
                } else out = out nc
            } else {
                out = out c
            }
        }
        return out
    }
    function field(line,    t, i, v) {
        t = trim(line)
        i = index(t, ":")
        if (!i) return ""
        v = trim(substr(t, i + 1))
        if (substr(v, 1, 1) != "\"") return ""
        v = substr(v, 2)
        sub(/,[ \t]*$/, "", v)
        if (substr(v, length(v), 1) == "\"") v = substr(v, 1, length(v) - 1)
        return unesc(v)
    }
    function emit(    n) {
        if (name == "" && orig == "" && subp == "") return
        n = split(orig, parts, "/")
        printf "%s\037%s\037%s\037%d\n", name, orig, subp, n
    }
    BEGIN { inproj = 0; inobj = 0; name = ""; orig = ""; subp = "" }
    {
        t = trim($0)
        if (t ~ /^"projects"[ \t]*:[ \t]*\[/) { inproj = 1; next }
        if (!inproj) next
        if (t ~ /^\]/) { if (inobj) { emit(); inobj = 0 } inproj = 0; next }
        if (t ~ /^[\{,]/) {
            sub(/^,/, "", t); t = trim(t)
            if (t ~ /^\{/) { inobj = 1; name = ""; orig = ""; subp = ""; next }
        }
        if (t ~ /^\}/) { if (inobj) { emit(); inobj = 0 }; next }
        if (!inobj) next
        if (t ~ /^"name"[ \t]*:/) name = field(t)
        else if (t ~ /^"original_path"[ \t]*:/) orig = field(t)
        else if (t ~ /^"backup_subpath"[ \t]*:/) subp = field(t)
    }
    END { if (inobj) emit() }
    ' "$1"
}

HOME_REAL="$(canon_path "$HOME_DIR")"
STAGE_REAL="$(canon_path "$STAGE_DIR")"

inside() { # <path> <root>
    [ "$1" = "$2" ] && return 0
    case "$1" in
        "$2"/*) return 0 ;;
    esac
    return 1
}

allowed_dest() {
    local rp
    rp="$(canon_path "$1")"
    local rel part root r
    if inside "$rp" "$HOME_REAL"; then
        [ "$rp" != "$HOME_REAL" ] || return 1
        rel="${rp#"$HOME_REAL"/}"
        local -a parts=()
        IFS='/' read -r -a parts <<< "$rel"
        for part in "${parts[@]}"; do
            case "$part" in
                .*) return 1 ;;
            esac
        done
        return 0
    fi
    for root in /sdcard /storage; do
        r="$(canon_path "$root")"
        if inside "$rp" "$r" && [ "$rp" != "$r" ]; then
            return 0
        fi
    done
    return 1
}

RESTORED_ROOTS=()
idx=0
TOTAL_ENTRIES="$(parse_manifest "$MANIFEST_FILE" | wc -l | tr -d ' ')"

if [ "$TOTAL_ENTRIES" -eq 0 ]; then
    echo "❌ No projects listed in manifest!"
    rm -rf "$STAGE_DIR"
    exit 1
fi

while IFS=$'\037' read -r raw_name orig_path backup_subpath depth; do
    [ -n "${raw_name}${orig_path}${backup_subpath}" ] || continue
    idx=$((idx + 1))

    # the manifest comes from the archive: a name is only a folder name, never a path
    raw_name="$(printf '%s' "$raw_name" | sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//' -e 's|/*$||')"
    name="${raw_name##*/}"
    while [[ "$name" == .* ]]; do
        name="${name#.}"
    done
    if [ -z "$name" ]; then
        name="project_${idx}"
    fi

    if [ -n "$CUSTOM_RESTORE_DIR" ]; then
        dest="${CUSTOM_RESTORE_DIR}/${name}"
    elif [ -n "$orig_path" ]; then
        dest="$orig_path"
    else
        dest="${HOME_DIR}/${name}"
    fi
    dest="$(canon_path "$dest")"

    if [ -z "$CUSTOM_RESTORE_DIR" ] && ! allowed_dest "$dest"; then
        safe_dest="${HOME_REAL}/restored_projects_${TIMESTAMP}/${name}"
        echo "  ⚠️ '${name}': '${dest}' is not a project folder (hidden or outside home and shared storage): restoring it to '${safe_dest}' instead"
        dest="$safe_dest"
    fi

    is_under_restored_parent=0
    for parent_p in "${RESTORED_ROOTS[@]+"${RESTORED_ROOTS[@]}"}"; do
        case "$dest" in
            "$parent_p"/*)
                is_under_restored_parent=1
                break
                ;;
        esac
    done
    if [ "$is_under_restored_parent" -eq 1 ]; then
        echo "  • [${idx}/${TOTAL_ENTRIES}] '${name}' is inside restored parent workspace -> Registered at '${dest}'"
        echo "RESTORED_PROJECT:${dest}:${name}"
        continue
    fi

    if [ -z "$backup_subpath" ] || [[ "$backup_subpath" == /* ]]; then
        echo "⚠️ Skipping ${name}: its folder in the archive ('${backup_subpath}') is outside the archive"
        continue
    fi
    source_path="$(canon_path "${STAGE_DIR}/${backup_subpath}")"
    # only files from this archive: a ../ or symlink escape would copy any folder (e.g. ~/.ssh) out to the destination
    if ! inside "$source_path" "$STAGE_REAL" || [ "$source_path" = "$STAGE_REAL" ]; then
        echo "⚠️ Skipping ${name}: its folder in the archive ('${backup_subpath}') is outside the archive"
        continue
    fi
    if [ ! -e "$source_path" ]; then
        echo "⚠️ Source directory for ${name} missing in archive: ${source_path}"
        continue
    fi

    echo "  • Restoring [${idx}/${TOTAL_ENTRIES}] '${name}' -> '${dest}'"

    if [ -e "$dest" ]; then
        if [ "$CONFLICT_STRATEGY" = "bak" ]; then
            bak_path="${dest}.bak.${TIMESTAMP}"
            echo "    📦 Existing directory backed up to: ${bak_path}"
            mv "$dest" "$bak_path"
            mkdir -p "$dest"
            cp -a "${source_path}/." "${dest}/"
        else
            echo "    ⚡ Overwriting files in existing directory: ${dest}"
            mkdir -p "$dest"
            cp -a "${source_path}/." "${dest}/"
        fi
    else
        mkdir -p "$(dirname "$dest")"
        cp -a "$source_path" "$dest"
    fi

    RESTORED_ROOTS+=("$dest")
    echo "    ✅ Successfully restored '${name}'"
    echo "RESTORED_PROJECT:${dest}:${name}"
done < <(
    parse_manifest "$MANIFEST_FILE" | sort -t $'\037' -k4,4n -k1,1
)

# Cleanup staging directory
rm -rf "$STAGE_DIR"

echo ""
echo "🎉 All projects restored successfully!"
echo "STATUS_SUCCESS"
