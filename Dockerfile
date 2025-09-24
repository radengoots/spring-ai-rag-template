# syntax=docker/dockerfile:1

ARG PG_MAJOR=18
ARG BETA_VERSION=beta3
FROM postgres:$PG_MAJOR$BETA_VERSION-bookworm
ARG PG_MAJOR

ADD https://github.com/pgvector/pgvector.git /tmp/pgvector

RUN apt-get update && \
		apt-mark hold locales && \
		apt-get install -y --no-install-recommends build-essential postgresql-server-dev-$PG_MAJOR && \
				cd /tmp/pgvector && \
				make clean && \
				make OPTFLAGS="" && \
				make install && \
				mkdir /usr/share/doc/pgvector && \
				cp LICENSE README.md /usr/share/doc/pgvector && \
				rm -r /tmp/pgvector && \
				apt-get remove -y build-essential postgresql-server-dev-$PG_MAJOR && \
				apt-get autoremove -y && \
				apt-mark unhold locales && \
				rm -rf /var/lib/apt/lists/*