// Package metrics provides utilities for retrieving system-level metrics
// such as CPU usage, memory usage, and disk usage.

package metrics

import (
	"github.com/shirou/gopsutil/cpu"
	"github.com/shirou/gopsutil/disk"
	"github.com/shirou/gopsutil/mem"
)

// SystemMetrics represents the current system resource usage.
// Values are expressed as percentages.
type SystemMetrics struct {
	CPUUsage    float64 `json:"cpu_usage"`
	MemoryUsage float64 `json:"memory_usage"`
	DiskUsage   float64 `json:"disk_usage"`
}

// GetSystemMetrics retrieves system-wide CPU, memory, and disk usage.
// It uses gopsutil to extract the data and returns a populated SystemMetrics
// struct or an error if metric collection fails.
//
// CPU usage is retrieved as the percentage of CPU used over a short interval.
// Memory usage represents the percentage of used virtual memory.
// Disk usage corresponds to the used percentage of the root filesystem.

func GetSystemMetrics() (SystemMetrics, error) {
	metrics := SystemMetrics{}

	cpuUsage, err := cpu.Percent(0, false)
	if err != nil {
		return metrics, err
	}
	metrics.CPUUsage = cpuUsage[0]

	virtualMemory, err := mem.VirtualMemory()
	if err != nil {
		return metrics, err
	}
	metrics.MemoryUsage = virtualMemory.UsedPercent

	diskUsage, err := disk.Usage("/")
	if err != nil {
		return metrics, err
	}
	metrics.DiskUsage = diskUsage.UsedPercent

	return metrics, nil
}
