# Base this image on core-image-minimal
include recipes-core/images/core-image-minimal.bb

# Include modules in rootfs
IMAGE_INSTALL += " \
	kernel-module-gadgetfs \
	kernel-module-dwc2 \
        "

IMAGE_INSTALL:append:raspberrypi4 = " kernel-module-v3d libudev "

IMAGE_INSTALL += " pitrezor "

customize_image() {
  rm -f ${IMAGE_ROOTFS}/etc/rcS.d/*keymap.sh
  rm -f ${IMAGE_ROOTFS}/etc/rcS.d/*bootlogd
  rm -f ${IMAGE_ROOTFS}/etc/rcS.d/*urandom
  rm -f ${IMAGE_ROOTFS}/etc/rcS.d/*banner.sh
  rm -f ${IMAGE_ROOTFS}/etc/rcS.d/*populate-volatile.sh
  rm -f ${IMAGE_ROOTFS}/etc/rcS.d/*dmesg.sh
  rm -f ${IMAGE_ROOTFS}/etc/rcS.d/*bootmisc.sh

  rm -f ${IMAGE_ROOTFS}/etc/rc5.d/*syslog
  rm -f ${IMAGE_ROOTFS}/etc/rc5.d/*rmnologin.sh
  rm -f ${IMAGE_ROOTFS}/etc/rc5.d/*mountnfs.sh
  rm -f ${IMAGE_ROOTFS}/etc/rc5.d/*stop-bootlogd
  rm -f ${IMAGE_ROOTFS}/etc/rc5.d/*networking

  echo "pitrezor" > ${IMAGE_ROOTFS}/etc/hostname

  echo "tz:5:respawn:/usr/bin/start_pitrezor" >> ${IMAGE_ROOTFS}/etc/inittab
  if [ -e ${IMAGE_ROOTFS}/usr/bin/start_mirrorhdmi ]; then
    echo "sm:5:respawn:/usr/bin/start_mirrorhdmi" >> ${IMAGE_ROOTFS}/etc/inittab
  fi

  echo "LABEL=boot /boot vfat defaults 0 0" >> ${IMAGE_ROOTFS}/etc/fstab

  echo "mkdir /dev/gadget && mount -t gadgetfs none /dev/gadget" >> ${IMAGE_ROOTFS}/etc/rcS.d/S10mountgadget
  chmod a+x ${IMAGE_ROOTFS}/etc/rcS.d/S10mountgadget
}

ROOTFS_POSTPROCESS_COMMAND:append = " customize_image; "

# Reproducible image: the same sources have to give the same bytes, so that anyone can compare
# their own build with a published one. Packages already are reproducible, these cover the image.
IMAGE_VERSION_SUFFIX = "-pitrezor"
PITREZOR_FS_UUID = "70697472-657a-4f72-8000-000000000001"
EXTRA_IMAGECMD:ext3 = "-i 4096 -L fs -U ${PITREZOR_FS_UUID} -E hash_seed=${PITREZOR_FS_UUID}"

oe_mkext234fs:prepend() {
  # mkfs and the fsck that follows it
  export E2FSPROGS_FAKE_TIME=${REPRODUCIBLE_TIMESTAMP_ROOTFS}
  export E2FSCK_TIME=${REPRODUCIBLE_TIMESTAMP_ROOTFS}
}

IMAGE_CMD:rpi-sdimg:prepend() {
    # used by mcopy
    export SOURCE_DATE_EPOCH=${REPRODUCIBLE_TIMESTAMP_ROOTFS}
    export TZ=UTC
    # mkfs.vfat picks a random volume id and uses the current time without --invariant
    mkdir -p ${WORKDIR}/invariant
    printf '#!/bin/sh\nexec %s --invariant "$@"\n' "$(command -v mkfs.vfat)" > ${WORKDIR}/invariant/mkfs.vfat
    chmod a+x ${WORKDIR}/invariant/mkfs.vfat
    export PATH="${WORKDIR}/invariant:$PATH"
}

IMAGE_CMD:rpi-sdimg:append() {
    # parted picks a random disk signature
    printf 'PITZ' | dd of=${SDIMG} bs=1 seek=440 conv=notrunc
}
