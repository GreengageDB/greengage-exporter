/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.greengagedb.exporter.collector.host;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public interface MemoryLimitsProvider {

    MemoryMetric rgMemoryLimitMetric();

    MemoryMetric hostMemoryLimitMetric();

    MemoryLimits getMemoryLimits(ResultSet rs, Map<String, Double> hostMemoryLimits) throws SQLException;

    record MemoryMetric(String name, String description) {
    }

    record V6() implements MemoryLimitsProvider {
        private static final MemoryMetric RG_MEMORY_LIMIT = new MemoryMetric(
                "mem_limit_percent",
                "Mem limit per resource group in percent (GG6)");
        private static final MemoryMetric HOST_MEMORY_LIMIT = new MemoryMetric(
                "gp_resource_group_memory_limit",
                "The maximum percentage of system memory on each segment host that can be allocated to resource groups (GG6)");

        @Override
        public MemoryMetric rgMemoryLimitMetric() {
            return RG_MEMORY_LIMIT;
        }

        @Override
        public MemoryMetric hostMemoryLimitMetric() {
            return HOST_MEMORY_LIMIT;
        }

        @Override
        public MemoryLimits getMemoryLimits(ResultSet rs, Map<String, Double> hostMemoryLimits) throws SQLException {
            return new MemoryLimits(
                    rs.getDouble("memory_limit"),
                    hostMemoryLimits.getOrDefault(rs.getString("hostname"), Double.NaN)
            );
        }
    }

    record V7() implements MemoryLimitsProvider {
        private static final MemoryMetric RG_MEMORY_LIMIT = new MemoryMetric(
                "mem_limit_mb",
                "Configured resource group memory limit per segment in MB (GG7)");
        private static final MemoryMetric HOST_MEMORY_LIMIT = new MemoryMetric(
                "rg_memory_limit_per_host_mb",
                "The configured resource group memory limit in MB per segment multiplied by the number of active primary segments on the host (GG7)");

        @Override
        public MemoryMetric rgMemoryLimitMetric() {
            return RG_MEMORY_LIMIT;
        }

        @Override
        public MemoryMetric hostMemoryLimitMetric() {
            return HOST_MEMORY_LIMIT;
        }

        @Override
        public MemoryLimits getMemoryLimits(ResultSet rs, Map<String, Double> hostMemoryLimits) throws SQLException {
            double memoryLimitMb = rs.getDouble("memory_limit");
            long activeSegmentCount = rs.getLong("active_segment_count");
            double memoryLimitPerHostMb = memoryLimitMb > 0 && activeSegmentCount > 0
                    ? memoryLimitMb * activeSegmentCount
                    : Double.NaN;
            return new MemoryLimits(memoryLimitMb, memoryLimitPerHostMb);
        }
    }
}
