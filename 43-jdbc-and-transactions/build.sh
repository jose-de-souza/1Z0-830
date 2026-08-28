#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"

rm -rf build
mkdir -p build/classes/jpa-mini build/classes/springboot-mini build/classes/app build/classes/test build/libs

javac --release 21 -Xlint:all -Werror -d build/classes/jpa-mini $(find src/jpa-mini -name '*.java' -print)
jar --create --file build/libs/jpa-mini.jar -C build/classes/jpa-mini .

javac --release 21 -Xlint:all -Werror --add-modules jdk.httpserver \
  -d build/classes/springboot-mini $(find src/springboot-mini -name '*.java' -print)
jar --create --file build/libs/springboot-mini.jar -C build/classes/springboot-mini .

javac --release 21 -Xlint:all -Werror --add-modules jdk.httpserver \
  -cp 'build/libs/*:h2-2.4.240.jar' -d build/classes/app $(find src/app -name '*.java' -print)

printf '%s\n' 'Built build/libs/jpa-mini.jar, build/libs/springboot-mini.jar, and Ecommerce.'