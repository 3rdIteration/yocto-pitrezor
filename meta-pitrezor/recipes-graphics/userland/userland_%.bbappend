# The build path would otherwise change the layout of the binaries. The libraries are in the
# default search path, so no rpath is needed.
EXTRA_OECMAKE += "-DCMAKE_SKIP_RPATH=ON"
