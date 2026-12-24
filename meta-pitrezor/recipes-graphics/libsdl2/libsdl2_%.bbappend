PACKAGECONFIG = "kmsdrm gles2"
DEPENDS += "udev"
BBCLASSEXTEND=""


FILESEXTRAPATHS:prepend := "${THISDIR}/files:"
SRC_URI += "file://evdev-null-check.patch"
