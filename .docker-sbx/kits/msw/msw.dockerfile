# Toolchains for the msw kit: JDK 21 (backend, see backend/build.gradle.kts) and Node 24 (same
# major as frontend/Dockerfile). Each is assembled under /out so that symlinks survive the copy.
FROM eclipse-temurin:21-jdk AS jdk
RUN mkdir -p /out/opt/java /out/usr/local/bin \
 && cp -a /opt/java/openjdk /out/opt/java/openjdk \
 && for exe in /opt/java/openjdk/bin/*; do ln -s "$exe" "/out/usr/local/bin/$(basename "$exe")"; done

FROM node:24-slim AS node
RUN mkdir -p /out/usr/local/bin /out/usr/local/lib \
 && cp -a /usr/local/bin/node /usr/local/bin/npm /usr/local/bin/npx /out/usr/local/bin/ \
 && cp -a /usr/local/lib/node_modules /out/usr/local/lib/node_modules

# A mixin contributes only what its recipe adds, so the final stage carries the toolchains alone.
FROM scratch
COPY --from=jdk /out/ /
COPY --from=node /out/ /
