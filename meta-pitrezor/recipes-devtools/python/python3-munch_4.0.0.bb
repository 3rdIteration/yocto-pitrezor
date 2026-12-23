SUMMARY = "A dot-accessible dictionary (a la JavaScript objects)."
HOMEPAGE = "https://github.com/Infinidat/munch"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE.txt;md5=f0291cd32b2d6a91d9b19970c94d0a46"

SRC_URI[sha256sum] = "542cb151461263216a4e37c3fd9afc425feeaf38aaa3025cd2a981fadb422235"

DEPENDS = "python3-pbr-native"

inherit pypi setuptools3

BBCLASSEXTEND = "native nativesdk"
