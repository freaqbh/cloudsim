package cloudsimExamplePackage;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Kelas untuk menghitung berbagai metrics dari hasil simulasi CloudSim
 */
public class MetricsCalculator {
    
    /**
     * Menghitung Total CPU Time (total waktu eksekusi semua cloudlets)
     */
    public static double calculateTotalCPUTime(List<Cloudlet> cloudlets) {
        double totalCPUTime = 0;
        for (Cloudlet cloudlet : cloudlets) {
            totalCPUTime += cloudlet.getActualCPUTime();
        }
        return totalCPUTime;
    }
    
    /**
     * Menghitung Total Wait Time (total waktu tunggu semua cloudlets)
     */
    public static double calculateTotalWaitTime(List<Cloudlet> cloudlets) {
        double totalWaitTime = 0;
        for (Cloudlet cloudlet : cloudlets) {
            double waitTime = cloudlet.getExecStartTime() - cloudlet.getSubmissionTime();
            totalWaitTime += waitTime;
        }
        return totalWaitTime;
    }
    
    /**
     * Menghitung Average Start Time
     */
    public static double calculateAverageStartTime(List<Cloudlet> cloudlets) {
        if (cloudlets.isEmpty()) return 0;
        double totalStartTime = 0;
        for (Cloudlet cloudlet : cloudlets) {
            totalStartTime += cloudlet.getExecStartTime();
        }
        return totalStartTime / cloudlets.size();
    }
    
    /**
     * Menghitung Average Execution Time
     */
    public static double calculateAverageExecutionTime(List<Cloudlet> cloudlets) {
        if (cloudlets.isEmpty()) return 0;
        double totalExecTime = 0;
        for (Cloudlet cloudlet : cloudlets) {
            totalExecTime += cloudlet.getActualCPUTime();
        }
        return totalExecTime / cloudlets.size();
    }
    
    /**
     * Menghitung Average Finish Time
     */
    public static double calculateAverageFinishTime(List<Cloudlet> cloudlets) {
        if (cloudlets.isEmpty()) return 0;
        double totalFinishTime = 0;
        for (Cloudlet cloudlet : cloudlets) {
            totalFinishTime += cloudlet.getFinishTime();
        }
        return totalFinishTime / cloudlets.size();
    }
    
    /**
     * Menghitung Throughput (jumlah cloudlets yang selesai per unit waktu)
     */
    public static double calculateThroughput(List<Cloudlet> cloudlets) {
        if (cloudlets.isEmpty()) return 0;
        double makespan = calculateMakespan(cloudlets);
        if (makespan == 0) return 0;
        return cloudlets.size() / makespan;
    }
    
    /**
     * Menghitung Makespan (waktu penyelesaian terakhir - waktu mulai pertama)
     */
    public static double calculateMakespan(List<Cloudlet> cloudlets) {
        if (cloudlets.isEmpty()) return 0;
        
        double minStartTime = Double.MAX_VALUE;
        double maxFinishTime = 0;
        
        for (Cloudlet cloudlet : cloudlets) {
            if (cloudlet.getExecStartTime() < minStartTime) {
                minStartTime = cloudlet.getExecStartTime();
            }
            if (cloudlet.getFinishTime() > maxFinishTime) {
                maxFinishTime = cloudlet.getFinishTime();
            }
        }
        
        return maxFinishTime - minStartTime;
    }
    
    /**
     * Menghitung Imbalance Degree (tingkat ketidakseimbangan beban antar VM)
     * ID = (Tmax - Tmin) / Tavg
     * dimana Tmax = makespan maksimum per VM, Tmin = makespan minimum per VM, Tavg = rata-rata makespan
     */
    public static double calculateImbalanceDegree(List<Cloudlet> cloudlets) {
        if (cloudlets.isEmpty()) return 0;
        
        // Menghitung makespan per VM
        Map<Integer, Double> vmMakespans = new HashMap<>();
        Map<Integer, Double> vmStartTimes = new HashMap<>();
        
        for (Cloudlet cloudlet : cloudlets) {
            int vmId = cloudlet.getVmId();
            double finishTime = cloudlet.getFinishTime();
            double startTime = cloudlet.getExecStartTime();
            
            if (!vmStartTimes.containsKey(vmId) || startTime < vmStartTimes.get(vmId)) {
                vmStartTimes.put(vmId, startTime);
            }
            
            if (!vmMakespans.containsKey(vmId) || finishTime > vmMakespans.get(vmId)) {
                vmMakespans.put(vmId, finishTime);
            }
        }
        
        // Menghitung makespan per VM (finish - start)
        double maxMakespan = 0;
        double minMakespan = Double.MAX_VALUE;
        double totalMakespan = 0;
        int vmCount = 0;
        
        for (Integer vmId : vmMakespans.keySet()) {
            double makespan = vmMakespans.get(vmId) - vmStartTimes.get(vmId);
            if (makespan > maxMakespan) maxMakespan = makespan;
            if (makespan < minMakespan) minMakespan = makespan;
            totalMakespan += makespan;
            vmCount++;
        }
        
        if (vmCount == 0) return 0;
        double avgMakespan = totalMakespan / vmCount;
        
        if (avgMakespan == 0) return 0;
        return (maxMakespan - minMakespan) / avgMakespan;
    }
    
    /**
     * Menghitung Resource Utilization (persentase penggunaan resource)
     * RU = (Total Execution Time) / (Total Available Time)
     */
    public static double calculateResourceUtilization(List<Cloudlet> cloudlets, List<Vm> vmList) {
        if (cloudlets.isEmpty() || vmList.isEmpty()) return 0;
        
        double makespan = calculateMakespan(cloudlets);
        double totalAvailableTime = makespan * vmList.size();
        
        if (totalAvailableTime == 0) return 0;
        
        double totalExecutionTime = 0;
        for (Cloudlet cloudlet : cloudlets) {
            totalExecutionTime += cloudlet.getActualCPUTime();
        }
        
        return (totalExecutionTime / totalAvailableTime) * 100;
    }
    
    /**
     * Menghitung Total Energy Consumption
     * Asumsi: Power per Host = 200W
     * Energy = Power × Time (dalam watt-seconds atau joules)
     */
    public static double calculateEnergyConsumption(List<Cloudlet> cloudlets, int hostCount, double powerPerHost) {
        if (cloudlets.isEmpty()) return 0;
        
        double makespan = calculateMakespan(cloudlets);
        
        // Energy = Power × Time × Number of Hosts
        // Power dalam Watt, Time dalam seconds
        return powerPerHost * makespan * hostCount;
    }
    
    /**
     * Mencetak semua metrics
     */
    public static void printMetrics(String algorithmName, List<Cloudlet> cloudlets, List<Vm> vmList, int hostCount, double powerPerHost) {
        System.out.println("\n========================================");
        System.out.println("METRICS: " + algorithmName);
        System.out.println("========================================");
        System.out.printf("Total CPU Time           : %.2f seconds\n", calculateTotalCPUTime(cloudlets));
        System.out.printf("Total Wait Time          : %.2f seconds\n", calculateTotalWaitTime(cloudlets));
        System.out.printf("Average Start Time       : %.2f seconds\n", calculateAverageStartTime(cloudlets));
        System.out.printf("Average Execution Time   : %.2f seconds\n", calculateAverageExecutionTime(cloudlets));
        System.out.printf("Average Finish Time      : %.2f seconds\n", calculateAverageFinishTime(cloudlets));
        System.out.printf("Throughput               : %.4f cloudlets/second\n", calculateThroughput(cloudlets));
        System.out.printf("Makespan                 : %.2f seconds\n", calculateMakespan(cloudlets));
        System.out.printf("Imbalance Degree         : %.4f\n", calculateImbalanceDegree(cloudlets));
        System.out.printf("Resource Utilization     : %.2f%%\n", calculateResourceUtilization(cloudlets, vmList));
        System.out.printf("Total Energy Consumption : %.2f Joules\n", calculateEnergyConsumption(cloudlets, hostCount, powerPerHost));
        System.out.println("========================================\n");
    }
}

