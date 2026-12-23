#!/bin/bash
# Build an image from this checkout, on a host with the packages from the Dockerfile installed
set -e

TAG=$1                          # tag or branch to check out first, leave empty to build the current checkout
export MACHINE=${2:-raspberrypi0-wifi} # raspberrypi0-wifi (default), raspberrypi0, raspberrypi4, raspberrypi4-64 or raspberrypi0-2w-64
export PITREZOR_CONFIG=${3:-default}   # default or seedsigner

cd "$(dirname "$0")"
if [ -n "$TAG" ]; then
	git checkout "$TAG"
fi
NAME=${4:-${TAG:-$(git describe --tags --always --dirty)}}
NAME=${NAME//\//-}

SUFFIX=
if [ "$PITREZOR_CONFIG" != default ]; then
	SUFFIX=-$PITREZOR_CONFIG
fi
IMGFILE=$(pwd)/imgs/pitrezor-$MACHINE$SUFFIX-$NAME.img

git submodule update --init

export BB_ENV_PASSTHROUGH_ADDITIONS="$BB_ENV_PASSTHROUGH_ADDITIONS PITREZOR_CONFIG DL_DIR SSTATE_DIR"
. poky/oe-init-build-env build
bitbake pitrezor-image

mkdir -p "$(dirname "$IMGFILE")"
cp tmp/deploy/images/$MACHINE/pitrezor-image-$MACHINE.rootfs.rpi-sdimg "$IMGFILE"

# Fixed date and no extra attributes, so that the zip is reproducible too
export TZ=UTC
touch -d 2020-01-01T00:00:00Z "$IMGFILE"
cd "$(dirname "$IMGFILE")"
IMGNAME=$(basename "$IMGFILE" .img)
rm -f "$IMGNAME.zip"
sha256sum "$IMGNAME.img" > "$IMGNAME.sha256"
zip -m -X -9 "$IMGNAME.zip" "$IMGNAME.img"
sha256sum "$IMGNAME.zip" >> "$IMGNAME.sha256"
cat "$IMGNAME.sha256"
