# build-own-redis

A Redis-compatible server built from scratch in Java, using NIO and the RESP2 protocol.

> Status: just started. Building this in public, one small step at a time.

## Goals

- Speak the real RESP protocol, so `redis-cli` works against it
- Strings, TTLs, lists, hashes, pub/sub
- Persistence with AOF and snapshots
- Tested against real Redis, with benchmarks

## Roadmap

- [ ] Maven project and NIO echo server
- [ ] RESP parser (incremental, handles partial reads)
- [ ] Command registry: PING, ECHO, SET, GET, DEL
- [ ] Expiry: EXPIRE, TTL (lazy and active)
- [ ] Lists and hashes
- [ ] Pub/Sub
- [ ] AOF persistence
- [ ] Snapshots
- [ ] Benchmarks vs real Redis

## License

MIT
