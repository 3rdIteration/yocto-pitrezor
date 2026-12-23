# Pinned, so that every build starts from the same system
FROM debian:bookworm@sha256:b67460dbc208490b4a9bc304fbf64bdbba683ac535343686e2fe5639eeffd9e6

RUN apt-get update && \
	apt-get install -y --no-install-recommends \
	bash build-essential ca-certificates chrpath cpio curl debianutils diffstat file gawk gcc git \
	iputils-ping libacl1 locales lz4 python3 python3-git python3-jinja2 python3-pexpect python3-pip \
	python3-subunit socat texinfo unzip wget xz-utils zip zstd && \
	rm -rf /var/lib/apt/lists/*

RUN echo "en_US.UTF-8 UTF-8" > /etc/locale.gen && locale-gen
ENV LANG=en_US.UTF-8

ARG BUILD_UID=30000
RUN useradd -ms /bin/bash build --uid $BUILD_UID

USER build
WORKDIR /home/build
RUN mkdir cache
