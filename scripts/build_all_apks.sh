#!/usr/bin/env bash
set -euo pipefail

# -----------------------------------------------------------------------------
# Origin Client APK Build & Output Packager
# Builds the app (originclnt release / originclnd debug). --x86_64 builds the x86_64 APK instead of the arm64 one
# (gradle -Pabi=x86_64); --chroot builds the arm64 APK with the Ubuntu chroot's Linux bridge (gradle -Pchroot=true).
# The normal arm64 release leaves that bridge out; the x86_64 APK always has it. Debug builds have it unless
# gradle -Pchroot=false.
# -----------------------------------------------------------------------------

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
OUTPUT_DIR="${ROOT_DIR}/output"

MODE="debug"
ABI="arm64"
CHROOT=""
for arg in "$@"; do
    case "$arg" in
        --release|-r) MODE="release" ;;
        --x86_64) ABI="x86_64" ;;
        --chroot) CHROOT="true" ;;
    esac
done
# file names: the arm64 build has none of these suffixes (the in-app updater asks for the name of its own build)
SUFFIX=""
ARCHIVE="originClient"
BRIDGE_ARCH="arm64"
GRADLE_ARGS=(-Pabi="${ABI}")
if [[ "${ABI}" == "x86_64" ]]; then
    SUFFIX="-x86_64"
    ARCHIVE="originClient-x86_64"
    BRIDGE_ARCH="amd64"
elif [[ "${CHROOT}" == "true" ]]; then
    SUFFIX="-chroot"
    ARCHIVE="originClient-chroot"
    GRADLE_ARGS+=(-Pchroot=true)
fi

echo "================================================================="
echo "🚀 Building Origin Client Packages in [${MODE^^}] mode for ${ABI}${SUFFIX:+ (${SUFFIX#-})}"
echo "================================================================="

# The version from version.json: the newer of its stable release and its beta, like the Gradle build. A missing or
# broken file stops here (Gradle says what is wrong with it).
VERSION_FILE="${ROOT_DIR}/version.json"
if [ ! -f "$VERSION_FILE" ]; then
    echo "❌ Error: version.json not found at ${VERSION_FILE}" >&2
    exit 1
fi
VERSION_CODE="$(sed -n 's/^  "version_code"[[:space:]]*:[[:space:]]*\([0-9][0-9]*\).*/\1/p' "$VERSION_FILE" | head -1)"
VERSION_NAME="$(sed -n 's/^  "version_name"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' "$VERSION_FILE" | head -1)"
BETA_CODE="$(sed -n 's/^    "version_code"[[:space:]]*:[[:space:]]*\([0-9][0-9]*\).*/\1/p' "$VERSION_FILE" | head -1)"
BETA_NAME="$(sed -n 's/^    "version_name"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' "$VERSION_FILE" | head -1)"
if [ -z "$VERSION_CODE" ] || [ -z "$VERSION_NAME" ]; then
    echo "❌ Error: could not read version_code/version_name from version.json" >&2
    exit 1
fi
CHANNEL="stable"
if [ -n "$BETA_CODE" ] && [ -n "$BETA_NAME" ] && [ "$BETA_CODE" -gt "$VERSION_CODE" ]; then
    VERSION_CODE="$BETA_CODE"
    VERSION_NAME="$BETA_NAME"
    CHANNEL="beta"
fi

echo "📦 Version Name: v${VERSION_NAME} (Code: ${VERSION_CODE}, ${CHANNEL})"
mkdir -p "${OUTPUT_DIR}"

APKS_SRC="${ROOT_DIR}/app/build/outputs/apk"
if [[ "${MODE}" == "release" ]]; then
    echo "🔨 Compiling Release (:app:assembleRelease)..."
    "${ROOT_DIR}/gradlew" -p "${ROOT_DIR}" :app:assembleRelease "${GRADLE_ARGS[@]}"
    # the release asset; the in-app updater downloads releases/download/v<version>/OriginClient-v<version><suffix>.apk
    cp "${APKS_SRC}/release/${ARCHIVE}-release.apk" "${OUTPUT_DIR}/OriginClient-v${VERSION_NAME}${SUFFIX}.apk"
else
    echo "🔨 Compiling Debug (:app:assembleDebug)..."
    "${ROOT_DIR}/gradlew" -p "${ROOT_DIR}" :app:assembleDebug "${GRADLE_ARGS[@]}"
    cp "${APKS_SRC}/debug/${ARCHIVE}-debug.apk" "${OUTPUT_DIR}/OriginClient-v${VERSION_NAME}${SUFFIX}-debug.apk"

    # the APK ships the bridge xz-compressed; the uncompressed build is kept under app/build
    if [[ -f "${ROOT_DIR}/app/build/intermediates/agyIdeBridge/agy_ide_bridge" ]]; then
        cp "${ROOT_DIR}/app/build/intermediates/agyIdeBridge/agy_ide_bridge" "${OUTPUT_DIR}/agy_ide_bridge-v${VERSION_NAME}-android-${BRIDGE_ARCH}"
    fi
fi

echo ""
echo "================================================================="
echo "✅ Build Complete! Generated Artifacts in: ${OUTPUT_DIR}"
echo "================================================================="
ls -lh "${OUTPUT_DIR}"/* 2>/dev/null || true
echo "================================================================="
