### Functional requirements:
1. Configurable rate limit
2. Request handling
3. Should support different rate limiting algorithms. Eg, Sliding window, counter based, leaky bucket, token bucket etc

### Non-functional requirements
1. Extensibility: Can add new rate limiter algorithms
2. Performance: Low latency
3. Concurrency: rate limit counter should be updated atomically