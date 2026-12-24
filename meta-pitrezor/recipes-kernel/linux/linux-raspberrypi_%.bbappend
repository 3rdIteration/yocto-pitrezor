FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"
SRC_URI += " \
           file://usb.cfg \
           file://usb_inode.patch \
           "

# Compresses the kernel. Without this it can be the gzip of the build host, and another version of it
# gives different bytes.
DEPENDS += "gzip-native"
