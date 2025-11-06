package cloudsimExamplePackage;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.Vm;
import java.util.*;

/**
 * Implementasi algoritma HEFT (Heterogeneous Earliest Finish Time) Scheduler
 * untuk scheduling cloudlets ke VMs di CloudSim
 */
public class HEFTScheduler {
    
    private List<Cloudlet> cloudletList;
    private List<Vm> vmList;
    private Map<Integer, Double> vmAvailableTime;
    private Map<Integer, Double> cloudletRank;
    
    /**
     * Constructor
     */
    public HEFTScheduler(List<Cloudlet> cloudletList, List<Vm> vmList) {
        this.cloudletList = cloudletList;
        this.vmList = vmList;
        this.vmAvailableTime = new HashMap<>();
        this.cloudletRank = new HashMap<>();
        
        // Inisialisasi available time untuk setiap VM
        for (Vm vm : vmList) {
            vmAvailableTime.put(vm.getId(), 0.0);
        }
    }
    
    /**
     * Melakukan scheduling menggunakan algoritma HEFT
     */
    public void schedule() {
        // Step 1: Compute rank untuk setiap cloudlet
        computeRanks();
        
        // Step 2: Sort cloudlets berdasarkan rank (descending order)
        List<Cloudlet> sortedCloudlets = new ArrayList<>(cloudletList);
        sortedCloudlets.sort((c1, c2) -> {
            double rank1 = cloudletRank.get(c1.getCloudletId());
            double rank2 = cloudletRank.get(c2.getCloudletId());
            return Double.compare(rank2, rank1); // Descending order
        });
        
        // Step 3: Assign setiap cloudlet ke VM dengan earliest finish time
        for (Cloudlet cloudlet : sortedCloudlets) {
            Vm selectedVm = selectVmWithEarliestFinishTime(cloudlet);
            if (selectedVm != null) {
                cloudlet.setVmId(selectedVm.getId());
                
                // Update available time untuk VM yang dipilih
                double executionTime = calculateExecutionTime(cloudlet, selectedVm);
                double currentAvailableTime = vmAvailableTime.get(selectedVm.getId());
                vmAvailableTime.put(selectedVm.getId(), currentAvailableTime + executionTime);
            }
        }
    }
    
    /**
     * Menghitung rank untuk setiap cloudlet
     * Rank = w̄ + max(c_{i,j} + rank_j) untuk semua successor j
     * Untuk kasus tanpa dependency graph (independent tasks), rank = computation cost
     */
    private void computeRanks() {
        for (Cloudlet cloudlet : cloudletList) {
            // Menghitung average computation cost across all VMs
            double avgComputationCost = calculateAverageComputationCost(cloudlet);
            
            // Untuk independent tasks (tanpa dependencies), rank = avg computation cost
            // Tambahkan variasi berdasarkan cloudlet length untuk prioritas
            double rank = avgComputationCost + (cloudlet.getCloudletLength() / 1000.0);
            
            cloudletRank.put(cloudlet.getCloudletId(), rank);
        }
    }
    
    /**
     * Menghitung average computation cost untuk cloudlet di semua VMs
     */
    private double calculateAverageComputationCost(Cloudlet cloudlet) {
        double totalCost = 0;
        for (Vm vm : vmList) {
            totalCost += calculateExecutionTime(cloudlet, vm);
        }
        return totalCost / vmList.size();
    }
    
    /**
     * Menghitung execution time untuk cloudlet pada VM tertentu
     * Execution Time = Cloudlet Length / VM MIPS
     */
    private double calculateExecutionTime(Cloudlet cloudlet, Vm vm) {
        return cloudlet.getCloudletLength() / vm.getMips();
    }
    
    /**
     * Memilih VM dengan earliest finish time untuk cloudlet
     */
    private Vm selectVmWithEarliestFinishTime(Cloudlet cloudlet) {
        Vm selectedVm = null;
        double minFinishTime = Double.MAX_VALUE;
        
        for (Vm vm : vmList) {
            double executionTime = calculateExecutionTime(cloudlet, vm);
            double availableTime = vmAvailableTime.get(vm.getId());
            double finishTime = availableTime + executionTime;
            
            if (finishTime < minFinishTime) {
                minFinishTime = finishTime;
                selectedVm = vm;
            }
        }
        
        return selectedVm;
    }
    
    /**
     * Mendapatkan rank dari cloudlet
     */
    public double getCloudletRank(int cloudletId) {
        return cloudletRank.getOrDefault(cloudletId, 0.0);
    }
    
    /**
     * Mendapatkan available time dari VM
     */
    public double getVmAvailableTime(int vmId) {
        return vmAvailableTime.getOrDefault(vmId, 0.0);
    }
    
    /**
     * Print scheduling information
     */
    public void printSchedulingInfo() {
        System.out.println("\n========================================");
        System.out.println("HEFT SCHEDULING INFORMATION");
        System.out.println("========================================");
        
        // Sort cloudlets by VM ID for better readability
        List<Cloudlet> sortedByVm = new ArrayList<>(cloudletList);
        sortedByVm.sort(Comparator.comparingInt(Cloudlet::getVmId));
        
        // Count cloudlets per VM
        Map<Integer, Integer> cloudletsPerVm = new HashMap<>();
        for (Cloudlet cloudlet : cloudletList) {
            int vmId = cloudlet.getVmId();
            cloudletsPerVm.put(vmId, cloudletsPerVm.getOrDefault(vmId, 0) + 1);
        }
        
        System.out.println("\nCloudlets Distribution per VM:");
        for (Map.Entry<Integer, Integer> entry : cloudletsPerVm.entrySet()) {
            System.out.printf("VM %d: %d cloudlets (Expected Time: %.2f seconds)\n", 
                entry.getKey(), entry.getValue(), vmAvailableTime.get(entry.getKey()));
        }
        
        System.out.println("\nTop 10 Cloudlets by Rank:");
        List<Cloudlet> topRanked = new ArrayList<>(cloudletList);
        topRanked.sort((c1, c2) -> {
            double rank1 = cloudletRank.get(c1.getCloudletId());
            double rank2 = cloudletRank.get(c2.getCloudletId());
            return Double.compare(rank2, rank1);
        });
        
        for (int i = 0; i < Math.min(10, topRanked.size()); i++) {
            Cloudlet c = topRanked.get(i);
            System.out.printf("Cloudlet %d: Rank=%.2f, Length=%d, Assigned to VM %d\n",
                c.getCloudletId(), cloudletRank.get(c.getCloudletId()), 
                c.getCloudletLength(), c.getVmId());
        }
        
        System.out.println("========================================\n");
    }
}
