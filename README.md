# yocto-pitrezor
OS linux platform for the pitrezor project (usign yocto)

This code is used to build the linux platform image for the raspberry pi zero and pi 4 to be able to run the pitrezor software at bootup.

Note: This process will download and build a large amount of software, so be sure to allow at least 50GB of space on the host system and expect the process to take several hours.

## How to build pitrezor image?

# Build Release from Source via Docker
This is the most reliable way to build your own copy of the release images via Docker. (This will automatically handle installing all requirements for the build environment)

The steps are:
1. [Install Docker](https://docs.docker.com/engine/installation/)
2. `git clone https://github.com/3rdIteration/yocto-pitrezor.git`
3. `cd yocto-pitrezor`
4. `./build-pitrezor.sh [TAG] [MACHINE] [CONFIG]`

* `TAG` is the tag, branch or commit to build, `1.15.0.0` for example. (Default: `master`)
* `MACHINE` is `raspberrypi0-wifi` (default, for all Pi Zero models), `raspberrypi4`, `raspberrypi4-64` or `raspberrypi0-2w-64`.
* `CONFIG` is `default` (I2C OLED) or `seedsigner` (works as is on stock SeedSigner hardware, Bitcoin-only firmware).

So for a SeedSigner with a Pi Zero: `./build-pitrezor.sh master raspberrypi0-wifi seedsigner`

This creates the file `imgs/pitrezor-MACHINE[-CONFIG]-TAG.zip`. Downloads and build results are kept in a Docker volume named `pitrezor-cache`, so later builds are much faster. (`docker volume rm pitrezor-cache` removes it)

The build uses all CPU cores and a lot of memory. To limit it: `DOCKER_ARGS="--cpuset-cpus 0-7 --memory 12g" ./build-pitrezor.sh ...`

# Verify a build against GitHub Actions
Images are reproducible: the same commit, machine and config give the same bytes. [GitHub Actions](https://github.com/3rdIteration/yocto-pitrezor/actions/workflows/build.yml) runs the same `build-pitrezor.sh` from scratch and lists the SHA256 of every image in the summary of each run.

To check one, build the same tag or commit yourself and compare the values in `imgs/*.sha256`. The `.img` value has to match in any case. The `.zip` value only matches if you used the same `TAG` argument, as the file name in the zip contains it.

# Build Release from Source natively
This process requires that you configure your environment to be able to use Bitbake. This allows you to make modifications to the recipe locally, as well as allowing you to modify/rebuild images without the full redownload/compile.

The steps are:
1. Install the packages listed in the [Dockerfile](Dockerfile) on a [Linux distribution supported by Yocto 5.0](https://docs.yoctoproject.org/5.0/ref-manual/system-requirements.html#supported-linux-distributions).
2. Clone the repository: `git clone https://github.com/3rdIteration/yocto-pitrezor.git` (This will clone this forked repo, not the official one by heneault)
3. Navigate to the repository source folder: `cd yocto-pitrezor`
4. `./build-pitrezor-nodocker.sh [TAG] [MACHINE] [CONFIG]` (Same options as above, but if TAG is left blank or is `''` the script builds whatever is currently checked out, including your local changes)

To build a local checkout of the firmware, create `build/conf/site.conf` with something like:

    PITREZOR_FIRMWARE_URI = "git:///path/to/trezor-firmware;protocol=file;branch=mybranch"
    PITREZOR_FIRMWARE_REV = "${AUTOREV}"

## Hardware & Build Note
The fbcp-ili9341 driver is not currently compatible with building or running natively in a 64bit environment. What this means is that if you intend to use a piTrezor in this way, you need to ensure that you are building 32-bit software for your system. (Typically this means simply leaving "-64" off the end of the platform name, so for a Raspberry Pi 4, your target platform would be `raspberrypi4`) _There is no real security or performance penalty from running piTrezor in 32-bit mode as opposed to 64-bit..._

## Configuration File Note
The piTrezor configuration file can be found in the `/boot` partition of the SD card after flashing it. (This will be the only partition visible if you are using something like a Windows PC)

The SeedSigner builds come with [these settings](meta-pitrezor/recipes-core/pitrezor/files/pitrezor-seedsigner.config). An example of the default configuration file can be seen below.

    # Scale factor of display when using hdmi or an FBCP-ILI9341 LCD HAT (1 to 16 inclusively)
    export TREZOR_OLED_SCALE=2
    
    # Type of oled to use
    #  NO OLED                  = 0
    #  OLED_ADAFRUIT_I2C_128x64 = 1
    #  OLED_SEEED_I2C_128x64    = 2
    #  OLED_SH1106_I2C_128x64   = 3
    #  OLED_ADAFRUIT_SPI_128x64 = 4
    #  OLED_SH1106_SPI_128x64   = 5
    export TREZOR_OLED_TYPE=3
    
    # Flip the display vertically. Set to 0 or 1 
    export TREZOR_OLED_FLIP=0
    
    # Set gpio number to use for the yes/no buttons
    export TREZOR_GPIO_YES=16
    export TREZOR_GPIO_NO=12
    
    # Enable fbcp-ili9431 based display if required (Don't set this to 1 if you have also enabled an SPI based display above)
    export ENABLE_FBCPILI9341_DISPLAY=1
	
	# Select Bitcoin Only Firmware if desired
    export BITCOIN_ONLY=0

By default, `ENABLE_FBCPILI9341_DISPLAY` option will support the [Waveshare 240x240 1.3inch LCD HAT](https://www.waveshare.com/1.3inch-lcd-hat.htm) that is used with the [SeedSigner](https://seedsigner.com/). If you want to use a different hat, you will need to modify the fbcp-ili9341 recipe with the cmake arguments found here: https://github.com/juj/fbcp-ili9341


