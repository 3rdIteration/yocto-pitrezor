#!/bin/bash
# Build an image from GitHub in a clean Docker container. The GitHub Actions build runs this same
# script, so both give an image with the same SHA256.
set -e

TAG=${1:-master}                # tag, branch or commit
MACHINE=${2:-raspberrypi0-wifi} # raspberrypi0-wifi (default), raspberrypi4, raspberrypi4-64 or raspberrypi0-2w-64
CONFIG=${3:-default}            # default or seedsigner
REPO=${REPO:-https://github.com/3rdIteration/yocto-pitrezor.git}
CACHE=${CACHE:-pitrezor-cache}  # docker volume with downloads and build cache, makes rebuilds fast
# DOCKER_ARGS: extra "docker run" options, "--cpuset-cpus 0-7 --memory 12g" for example
IMAGE=pitrezor-build
CONTAINER=pitrezor-build-$$

cd "$(dirname "$0")"
mkdir -p imgs

docker build -t $IMAGE .

trap 'docker rm -f $CONTAINER > /dev/null 2>&1 || true' EXIT
# The path in the container has to stay the same for reproducible builds
docker run --name $CONTAINER $DOCKER_ARGS -v "$CACHE:/home/build/cache" \
	-e DL_DIR=/home/build/cache/downloads -e SSTATE_DIR=/home/build/cache/sstate-cache \
	$IMAGE /bin/bash -c "set -e
git init -q yocto-pitrezor
cd yocto-pitrezor
git fetch -q --depth 1 $REPO $TAG
git checkout -q FETCH_HEAD
echo 'INHERIT += \"rm_work\"' > build/conf/site.conf
./build-pitrezor-nodocker.sh '' $MACHINE $CONFIG $TAG"

docker cp $CONTAINER:/home/build/yocto-pitrezor/imgs/. imgs/
