SUMMARY = "Nanopb generator, in the version pinned by trezor-firmware (uv.lock)"
HOMEPAGE = "https://jpa.kapsi.fi/nanopb/"
LICENSE = "Zlib"
LIC_FILES_CHKSUM = "file://pyproject.toml;beginline=6;endline=6;md5=05ee83e904130c2c21c0b071967c01aa"

SRC_URI[sha256sum] = "96244de4e41b986ac5778196e66708195bad503e95dece5dc3a2e739527d7e26"

DEPENDS = "protobuf-native"

inherit pypi python_poetry_core

# Generate this with our protoc instead of using the prebuilt one
do_compile:prepend() {
    sed -i -e 's/poetry.masonry.api/poetry.core.masonry.api/' -e 's/poetry>=0.12/poetry-core/' ${S}/pyproject.toml
    rm -rf ${S}/nanopb/generator/proto/__pycache__ ${S}/nanopb/generator/proto/nanopb_pb2.py
    protoc -I${S}/nanopb/generator/proto --python_out=${S}/nanopb/generator/proto nanopb.proto
}

RDEPENDS:${PN} = "python3-protobuf protobuf-compiler"

BBCLASSEXTEND = "native nativesdk"
