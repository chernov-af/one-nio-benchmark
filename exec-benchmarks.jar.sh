#!/bin/bash

java -jar target/benchmarks.jar jmh.benchmarks.regexp=SerializationBenchmark\.serializeListCustomized\(.*\) jmh.need.fork=true jmh.thread.count=1 jmh.warmup.time.seconds=5 jmh.measurement.time.seconds=5
