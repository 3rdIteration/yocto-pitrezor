SUMMARY = "Pitrezor application"

LICENSE = "GPL-3.0-only"
LIC_FILES_CHKSUM = "file://legacy/COPYING;md5=e6a600fd5e1d9cbde2d983680233ad02"

# fbcp-ili9341 (the SeedSigner / Waveshare LCD hat mirror) is 32-bit only
DEPENDS = "libsdl2 bcm2835 protobuf-native python3-protobuf-native python3-click-native dos2unix-native python3-mako-native python3-munch-native python3-nanopb-native"
RDEPENDS:${PN} = "rng-tools rng-tools-service dos2unix libegl-mesa libgles2-mesa mesa-megadriver libgbm libdrm"
RDEPENDS:${PN}:append:arm = " fbcp-ili9341"

inherit pkgconfig python3native siteinfo

# Point these somewhere else (e.g. from conf/site.conf) to build a local firmware checkout
PITREZOR_FIRMWARE_URI ?= "git://github.com/3rdIteration/trezor-firmware-pitrezor.git;protocol=https;nobranch=1"
PITREZOR_FIRMWARE_REV ?= "823a00bed1d930c37da0273e604e105db82f73f4"

# "default" (I2C OLED) or "seedsigner" (stock SeedSigner hardware, Bitcoin-only firmware)
PITREZOR_CONFIG ?= "default"
PITREZOR_CONFIG_FILE = "${@'pitrezor.config' if d.getVar('PITREZOR_CONFIG') == 'default' else 'pitrezor-%s.config' % d.getVar('PITREZOR_CONFIG')}"

SRC_URI = "${PITREZOR_FIRMWARE_URI} \
           file://start_pitrezor \
           file://${PITREZOR_CONFIG_FILE} \
          "

SRCREV = "${PITREZOR_FIRMWARE_REV}"

S = "${WORKDIR}/git"

# Only the submodules the legacy firmware needs; the firmware commit pins their revisions
FIRMWARE_SUBMODULES = "vendor/QR-Code-generator vendor/libopencm3 vendor/nanopb vendor/secp256k1-zkp"

do_configure[network] = "1"
do_configure() {
    cd ${S}
    git submodule update --init ${FIRMWARE_SUBMODULES}
}

build_firmware() {
    export BITCOIN_ONLY=$1

    oe_runmake -C ${S}/legacy clean
    oe_runmake -C ${S}/legacy/emulator clean
    oe_runmake -C ${S}/legacy/emulator/pizero clean
    oe_runmake -C ${S}/legacy/firmware clean
    oe_runmake -C ${S}/legacy/firmware/protob clean

    oe_runmake -C ${S}/legacy/emulator/pizero
    oe_runmake -C ${S}/legacy/emulator
    # these two have generated headers without complete dependencies
    oe_runmake -j1 -C ${S}/legacy/firmware/protob
    oe_runmake -j1 -C ${S}/legacy
    oe_runmake -j1 -C ${S}/legacy/firmware trezor.elf
    cp ${S}/legacy/firmware/trezor.elf ${B}/$2
}

do_compile() {
    export EMULATOR=1
    export PIZERO=1
    export CPUFLAGS=""
    export ARCH_BITS=${SITEINFO_BITS}
    export CC_FOR_BUILD="${BUILD_CC}"

    build_firmware 1 pitrezor-bitcoinonly
    build_firmware 0 pitrezor-universal
}

do_install() {
    install -d ${D}${bindir}
    install -d ${D}${datadir}/pitrezor
    install -m 0755 ${WORKDIR}/start_pitrezor ${D}${bindir}
    install -m 0755 ${B}/pitrezor-universal ${D}${bindir}
    install -m 0755 ${B}/pitrezor-bitcoinonly ${D}${bindir}
    install -m 0444 ${WORKDIR}/${PITREZOR_CONFIG_FILE} ${D}${datadir}/pitrezor/pitrezor.config
    unix2dos ${D}${datadir}/pitrezor/pitrezor.config
}

FILES:${PN} = "${bindir} ${datadir}/pitrezor"
