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
# Origin Client Projects Backup Packager
# ==============================================================================
set -euo pipefail

PREFIX_DIR="${PREFIX:-$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)}"
HOME_DIR="${HOME:-$(dirname "$PREFIX_DIR")/home}"
TMP_ROOT="${TMPDIR:-${PREFIX_DIR}/tmp}"
mkdir -p "$TMP_ROOT"

BACKUP_DIR="/sdcard/Download/OriginClient/backups"
TIMESTAMP="$(date +"%Y-%m-%d-%H-%M-%S")"
ZIP_BASENAME="projects_backup_${TIMESTAMP}.zip"
OUTPUT_ZIP="${1:-${BACKUP_DIR}/${ZIP_BASENAME}}"
if [ -z "$OUTPUT_ZIP" ]; then
    OUTPUT_ZIP="${BACKUP_DIR}/${ZIP_BASENAME}"
fi
BACKUP_MODE="${2:-git}" # "git" (exclude ignored/node_modules) or "full" (raw exact archive)
shift 2 || true

echo "================================================"
echo "       Origin Client Projects Backup Packager   "
echo "================================================"
echo "Output Archive : $OUTPUT_ZIP"
echo "Backup Mode    : $BACKUP_MODE (git-aware / full)"
echo "Temp Dir       : $TMP_ROOT"
echo "Timestamp      : $TIMESTAMP"
echo "================================================"

RAW_PATHS=()

# Collect project paths from remaining arguments or file
if [ $# -ge 2 ] && [ "$1" = "--paths-file" ]; then
    PATHS_FILE="$2"
    if [ -f "$PATHS_FILE" ]; then
        while IFS= read -r line || [ -n "$line" ]; do
            line="$(printf '%s' "$line" | tr -d '\r' | sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//')"
            if [ -n "$line" ]; then
                RAW_PATHS+=("$line")
            fi
        done < "$PATHS_FILE"
    fi
else
    for arg in "$@"; do
        if [ -n "$arg" ]; then
            RAW_PATHS+=("$arg")
        fi
    done
fi

STAGE_DIR="${TMP_ROOT}/originclient_project_stage_${TIMESTAMP}_$$"
rm -rf "$STAGE_DIR"
mkdir -p "$STAGE_DIR/projects"

MANIFEST_FILE="$STAGE_DIR/antigem_project_manifest.json"
ENTRIES_FILE="$STAGE_DIR/.manifest_entries.tmp"
: > "$ENTRIES_FILE"
FIRST_ENTRY=1
ENTRY_COUNT=0
ROOT_COUNT=0
ROOT_PATHS=()
ROOT_SUBDIRS=()

canon_path() {
    if command -v realpath >/dev/null 2>&1; then
        realpath -m -- "$1" 2>/dev/null && return 0
    fi
    case "$1" in
        /*) printf '%s\n' "$1" ;;
        *) printf '%s/%s\n' "$PWD" "$1" ;;
    esac
}

json_escape() {
    printf '%s' "$1" | awk '
    BEGIN { RS = "\0" }
    {
        gsub(/\\/, "\\\\")
        gsub(/"/, "\\\"")
        gsub(/\t/, "\\t")
        gsub(/\r/, "")
        gsub(/\n/, "\\n")
        printf "%s", $0
    }'
}

append_entry() {
    local name="$1" orig="$2" subpath="$3" parent="$4"
    ENTRY_COUNT=$((ENTRY_COUNT + 1))
    if [ "$FIRST_ENTRY" -eq 1 ]; then
        FIRST_ENTRY=0
    else
        printf ',\n' >> "$ENTRIES_FILE"
    fi
    {
        printf '    {\n'
        printf '      "name": "%s",\n' "$(json_escape "$name")"
        printf '      "original_path": "%s",\n' "$(json_escape "$orig")"
        if [ -n "$parent" ]; then
            printf '      "backup_subpath": "%s",\n' "$(json_escape "$subpath")"
            printf '      "parent_root": "%s"\n' "$(json_escape "$parent")"
        else
            printf '      "backup_subpath": "%s"\n' "$(json_escape "$subpath")"
        fi
        printf '    }'
    } >> "$ENTRIES_FILE"
}

HOME_REAL="$(canon_path "$HOME_DIR")"
HOME_PARENT="$(dirname "$HOME_REAL")"

# 1. Normalize and filter paths (exclude $HOME, its parent and /, require a directory)
VALID_PATHS=()
declare -A SEEN_PATHS=()
for raw in "${RAW_PATHS[@]}"; do
    p="$raw"
    case "$p" in
        "~") p="$HOME_DIR" ;;
        "~/"*) p="${HOME_DIR}/${p#\~/}" ;;
    esac
    p="$(printf '%s' "$p" | sed -e 's/^[[:space:]]*//' -e 's/[[:space:]]*$//')"
    [ -n "$p" ] || continue
    if [ ! -d "$p" ]; then
        continue
    fi
    abs="$(cd -- "$p" 2>/dev/null && pwd -P)" || continue
    if [ "$abs" = "/" ] || [ "$abs" = "$HOME_REAL" ] || [ "$abs" = "$HOME_PARENT" ]; then
        echo "⚠️ Skipping root/home path '$abs' (Project backups must be specific project folders)."
        continue
    fi
    if [ -z "${SEEN_PATHS[$abs]+x}" ]; then
        SEEN_PATHS["$abs"]=1
        VALID_PATHS+=("$abs")
    fi
done

if [ ${#VALID_PATHS[@]} -eq 0 ]; then
    echo "❌ Error: No valid project directories selected for backup."
    rm -rf "$STAGE_DIR"
    exit 1
fi

# Ancestors first so nested projects are stored only inside their parent
while IFS=$'\t' read -r _ p; do
    [ -n "$p" ] || continue
    proj_name="$(basename "$p")"
    [ -n "$proj_name" ] || proj_name="project_$((ROOT_COUNT + 1))"

    parent_root=""
    parent_subdir=""
    for i in "${!ROOT_PATHS[@]}"; do
        r="${ROOT_PATHS[$i]}"
        case "$p" in
            "$r"/*)
                parent_root="$r"
                parent_subdir="${ROOT_SUBDIRS[$i]}"
                break
                ;;
        esac
    done

    if [ -n "$parent_root" ]; then
        rel_subpath="${p#"$parent_root"/}"
        backup_subpath="projects/${parent_subdir}/${rel_subpath}"
        echo "  • Project '$proj_name' ($p) is inside already selected parent '$(basename "$parent_root")'."
        echo "    -> Referencing within parent archive at '$backup_subpath' without duplicate copy."
        append_entry "$proj_name" "$p" "$backup_subpath" "$parent_root"
        continue
    fi

    ROOT_COUNT=$((ROOT_COUNT + 1))
    safe_subdir="proj_${ROOT_COUNT}_${proj_name}"
    target_stage_proj="${STAGE_DIR}/projects/${safe_subdir}"
    mkdir -p "$target_stage_proj"
    ROOT_PATHS+=("$p")
    ROOT_SUBDIRS+=("$safe_subdir")

    echo "  • Packaging independent project [${ROOT_COUNT}] '$proj_name' from '$p'..."

    if [ "$BACKUP_MODE" = "git" ] && [ -d "$p/.git" ]; then
        echo "      Using git-aware packaging (excluding gitignore & untracked ignored items)..."
        if ! (
            cd "$p" &&
            git ls-files --cached --others --exclude-standard -z |
                tar --null -T - -cf - |
                tar -xf - -C "$target_stage_proj"
        ); then
            echo "      Git archive pipe fallback: copying all files"
            rm -rf "$target_stage_proj"
            mkdir -p "$target_stage_proj"
            tar -cf - -C "$p" . | tar -xf - -C "$target_stage_proj"
        fi
        # essential git metadata (config, HEAD, refs)
        if [ -d "$p/.git" ]; then
            mkdir -p "$target_stage_proj/.git"
            for meta_f in config HEAD description; do
                if [ -f "$p/.git/$meta_f" ]; then
                    cp -a "$p/.git/$meta_f" "$target_stage_proj/.git/$meta_f"
                fi
            done
            if [ -d "$p/.git/refs" ]; then
                mkdir -p "$target_stage_proj/.git/refs"
                cp -a "$p/.git/refs/." "$target_stage_proj/.git/refs/"
            fi
        fi
    elif [ "$BACKUP_MODE" = "git" ]; then
        echo "      Non-git directory: copying with exclusion of node_modules and build caches..."
        tar \
            --exclude=node_modules --exclude=.venv --exclude=venv --exclude=__pycache__ \
            --exclude=.next --exclude=.turbo --exclude=.gradle --exclude=target --exclude=build \
            --exclude=.cache --exclude='*.sock' --exclude='*.pyc' --exclude='*.log' \
            -cf - -C "$p" . | tar -xf - -C "$target_stage_proj"
    else
        echo "      Full raw archive: copying all files, symlinks and permissions..."
        tar -cf - -C "$p" . | tar -xf - -C "$target_stage_proj"
    fi

    append_entry "$proj_name" "$p" "projects/${safe_subdir}" ""
done < <(
    for p in "${VALID_PATHS[@]}"; do
        depth="$(awk -v s="$p" 'BEGIN { n = split(s, a, "/"); print n }')"
        printf '%s\t%s\n' "$depth" "$p"
    done | sort -t $'\t' -k1,1n -k2,2
)

{
    printf '{\n'
    printf '  "version": 1,\n'
    printf '  "timestamp": "%s",\n' "$(json_escape "$TIMESTAMP")"
    printf '  "backup_mode": "%s",\n' "$(json_escape "$BACKUP_MODE")"
    printf '  "total_projects": %d,\n' "$ENTRY_COUNT"
    printf '  "projects": [\n'
    cat "$ENTRIES_FILE"
    printf '\n  ]\n'
    printf '}\n'
} > "$MANIFEST_FILE"
rm -f "$ENTRIES_FILE"

echo ""
echo "✅ Successfully prepared ${ROOT_COUNT} projects for packaging."

echo ""
echo "[2/3] Compressing into zip archive..."
TEMP_ZIP="${TMP_ROOT}/originclient_projects_bundle_${TIMESTAMP}_$$.zip"
rm -f "$TEMP_ZIP"

TOTAL_ITEMS=$( { find "$STAGE_DIR" 2>/dev/null || true; } | wc -l)
TOTAL_ITEMS=$((TOTAL_ITEMS + 0))

(
    cd "$STAGE_DIR"
    ZIP_CMD=(zip -r -y "$TEMP_ZIP" .)
    { "${ZIP_CMD[@]}" 2>/dev/null || true; } | awk -v total="$TOTAL_ITEMS" '
    BEGIN {
        cols = 12;
        count = 0;
    }
    /^  adding: / {
        count++;
        pct = (total > 0) ? int(count * 100 / total) : 0;
        if (pct > 100) pct = 100;
        if (count % 20 == 0 || count == total || pct == 100) {
            filled = int(pct * cols / 100);
            bar = "";
            for (i = 0; i < filled; i++) bar = bar "=";
            if (filled < cols) {
                bar = bar ">";
                for (i = length(bar); i < cols; i++) bar = bar " ";
            }
            printf("\r\033[K [\033[32m%s\033[0m] \033[1;33m%3d%%\033[0m (%d/%d)", bar, pct, count, total);
            fflush();
        }
    }
    END {
        bar = "";
        for (i = 0; i < cols; i++) bar = bar "=";
        printf("\r\033[K [\033[32m%s\033[0m] \033[1;32m100%%\033[0m (%d/%d)\n", bar, count, count);
    }
    '
)

echo "[3/3] Saving final archive to storage..."
mkdir -p "$(dirname "$OUTPUT_ZIP")"
cp "$TEMP_ZIP" "$OUTPUT_ZIP"
rm -f "$TEMP_ZIP"
rm -rf "$STAGE_DIR"

ARCHIVE_SIZE=$(du -h "$OUTPUT_ZIP" 2>/dev/null | cut -f1 || echo "unknown")
echo ""
echo "🎉 Projects Backup Complete!"
echo "      ✅ Archive Size : $ARCHIVE_SIZE"
echo "      ✅ Saved to     : $OUTPUT_ZIP"
echo "STATUS_SUCCESS"
