# Encoding Benchmark

Local benchmark for phase-1 encoding pipeline (`SourceIdGenerator` + `IdMixer` + `Base62Codec`) was run with:

- Command:
  - `mkdir -p build/bench-classes && javac -d build/bench-classes src/main/java/org/example/encoding/*.java && java -cp build/bench-classes org.example.encoding.EncodingBenchmarkRunner 2000000`
- Machine: local development environment
- Total generated IDs: `2,000,000`

## Results

- Elapsed time: `0.48811225` seconds
- Throughput: `4,097,418` IDs/sec

## Interpretation vs target

- Daily target: `100,000,000/day` ~= `1,157 IDs/sec` average
- Measured single-process headroom: `>4M IDs/sec`
- This provides substantial margin for burst traffic, even after adding API, storage, and network overhead in later phases.
