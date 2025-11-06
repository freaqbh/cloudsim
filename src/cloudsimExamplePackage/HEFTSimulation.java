package cloudsimExamplePackage;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

import java.io.BufferedReader;
import java.io.FileReader;
import java.text.DecimalFormat;
import java.util.*;

/**
 * Simulasi CloudSim dengan HEFT Scheduler
 */
public class HEFTSimulation {
    
    // Configuration
    private static final int NUM_DATACENTERS = 6;
    private static final int NUM_HOSTS_PER_DATACENTER = 3;
    private static final int NUM_VMS_PER_HOST = 3;
    private static final double POWER_PER_HOST = 200.0; // Watts
    
    // Host Specifications
    private static final int HOST_RAM = 6144; // MB
    private static final int HOST_STORAGE = 1000000; // MB
    private static final int HOST_BW = 10000; // Mbps
    private static final int HOST_PE = 1;
    private static final int HOST_MIPS = 6000;
    private static final double HOST_COST = 3.0;
    
    // VM Specifications
    private static final int VM_RAM = 512; // MB
    private static final int VM_STORAGE = 10000; // MB
    private static final int VM_BW = 1000; // Mbps
    private static final int VM_MIPS = 1000;
    
    // Cloudlet Specifications
    private static final int CLOUDLET_FILE_SIZE = 300; // MB
    private static final int CLOUDLET_OUTPUT_SIZE = 300; // MB
    
    private List<Cloudlet> cloudletList;
    private List<Vm> vmList;
    private List<Datacenter> datacenterList;
    private DatacenterBroker broker;
    
    /**
     * Run simulation dengan HEFT Scheduler
     */
    public List<Cloudlet> runSimulation(String datasetPath) {
        try {
            // Step 1: Initialize CloudSim
            System.out.println("Initializing CloudSim with HEFT Scheduler...");
            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            boolean trace_flag = false;
            CloudSim.init(num_user, calendar, trace_flag);
            
            // Step 2: Create Datacenters
            datacenterList = new ArrayList<>();
            for (int i = 0; i < NUM_DATACENTERS; i++) {
                Datacenter datacenter = createDatacenter("Datacenter_" + i);
                datacenterList.add(datacenter);
            }
            
            // Step 3: Create Broker
            broker = createBroker("Broker_HEFT");
            int brokerId = broker.getId();
            
            // Step 4: Create VMs
            vmList = createVMs(brokerId);
            broker.submitVmList(vmList);
            
            // Step 5: Read dataset and create Cloudlets
            cloudletList = createCloudletsFromDataset(datasetPath, brokerId);
            
            // Step 6: Apply HEFT Scheduling
            System.out.println("Applying HEFT Scheduling...");
            HEFTScheduler heftScheduler = new HEFTScheduler(cloudletList, vmList);
            heftScheduler.schedule();
            heftScheduler.printSchedulingInfo();
            
            // Step 7: Submit Cloudlets to Broker
            broker.submitCloudletList(cloudletList);
            
            // Step 8: Start Simulation
            System.out.println("Starting simulation...");
            CloudSim.startSimulation();
            
            // Step 9: Get results
            List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();
            
            CloudSim.stopSimulation();
            
            return finishedCloudlets;
            
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error in HEFT Simulation: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Create Datacenter
     */
    private Datacenter createDatacenter(String name) {
        List<Host> hostList = new ArrayList<>();
        
        // Create hosts for this datacenter
        for (int i = 0; i < NUM_HOSTS_PER_DATACENTER; i++) {
            List<Pe> peList = new ArrayList<>();
            
            for (int j = 0; j < HOST_PE; j++) {
                peList.add(new Pe(j, new PeProvisionerSimple(HOST_MIPS)));
            }
            
            int hostId = hostList.size();
            
            Host host = new Host(
                hostId,
                new RamProvisionerSimple(HOST_RAM),
                new BwProvisionerSimple(HOST_BW),
                HOST_STORAGE,
                peList,
                new VmSchedulerTimeShared(peList)
            );
            
            hostList.add(host);
        }
        
        String arch = "x86";
        String os = "Linux";
        String vmm = "Xen";
        double time_zone = 10.0;
        double cost = HOST_COST;
        double costPerMem = 0.05;
        double costPerStorage = 0.001;
        double costPerBw = 0.0;
        
        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
            arch, os, vmm, hostList, time_zone, cost, costPerMem, costPerStorage, costPerBw
        );
        
        Datacenter datacenter = null;
        try {
            datacenter = new Datacenter(name, characteristics, 
                new VmAllocationPolicySimple(hostList), new LinkedList<Storage>(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return datacenter;
    }
    
    /**
     * Create VMs
     */
    private List<Vm> createVMs(int brokerId) {
        List<Vm> vms = new ArrayList<>();
        
        int totalVms = NUM_DATACENTERS * NUM_HOSTS_PER_DATACENTER * NUM_VMS_PER_HOST;
        
        for (int i = 0; i < totalVms; i++) {
            Vm vm = new Vm(
                i,
                brokerId,
                VM_MIPS,
                1, // number of CPUs
                VM_RAM,
                VM_BW,
                VM_STORAGE,
                "Xen",
                new CloudletSchedulerTimeShared()
            );
            vms.add(vm);
        }
        
        System.out.println("Created " + vms.size() + " VMs");
        return vms;
    }
    
    /**
     * Create Cloudlets from dataset file
     */
    private List<Cloudlet> createCloudletsFromDataset(String datasetPath, int brokerId) {
        List<Cloudlet> cloudlets = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader(datasetPath))) {
            String line;
            int cloudletId = 0;
            
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                // Parse cloudlet length from dataset
                // Format: bisa jadi "number" atau "line_number|number"
                String[] parts = line.split("\\|");
                long length = Long.parseLong(parts[parts.length - 1].trim());
                
                UtilizationModel utilizationModel = new UtilizationModelFull();
                
                Cloudlet cloudlet = new Cloudlet(
                    cloudletId,
                    length,
                    1, // number of PEs
                    CLOUDLET_FILE_SIZE,
                    CLOUDLET_OUTPUT_SIZE,
                    utilizationModel,
                    utilizationModel,
                    utilizationModel
                );
                
                cloudlet.setUserId(brokerId);
                cloudlets.add(cloudlet);
                cloudletId++;
            }
            
            System.out.println("Created " + cloudlets.size() + " cloudlets from dataset: " + datasetPath);
            
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error reading dataset: " + e.getMessage());
        }
        
        return cloudlets;
    }
    
    /**
     * Create Broker
     */
    private DatacenterBroker createBroker(String name) {
        DatacenterBroker broker = null;
        try {
            broker = new DatacenterBroker(name);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return broker;
    }
    
    /**
     * Print cloudlet results
     */
    public void printCloudletList(List<Cloudlet> list) {
        int size = list.size();
        Cloudlet cloudlet;
        
        String indent = "    ";
        System.out.println();
        System.out.println("========== OUTPUT (HEFT Scheduler) ==========");
        System.out.println("Cloudlet ID" + indent + "STATUS" + indent +
            "Datacenter ID" + indent + "VM ID" + indent + "Time" + indent +
            "Start Time" + indent + "Finish Time");
        
        DecimalFormat dft = new DecimalFormat("###.##");
        for (int i = 0; i < size; i++) {
            cloudlet = list.get(i);
            System.out.print(indent + cloudlet.getCloudletId() + indent + indent);
            
            if (cloudlet.getCloudletStatus() == Cloudlet.SUCCESS) {
                System.out.print("SUCCESS");
                
                System.out.println(indent + indent + cloudlet.getResourceId() +
                    indent + indent + indent + cloudlet.getVmId() +
                    indent + indent + dft.format(cloudlet.getActualCPUTime()) +
                    indent + indent + dft.format(cloudlet.getExecStartTime()) +
                    indent + indent + dft.format(cloudlet.getFinishTime()));
            }
        }
        System.out.println("=============================================\n");
    }
    
    /**
     * Get total number of hosts
     */
    public int getTotalHosts() {
        return NUM_DATACENTERS * NUM_HOSTS_PER_DATACENTER;
    }
    
    /**
     * Get power per host
     */
    public double getPowerPerHost() {
        return POWER_PER_HOST;
    }
    
    /**
     * Get VM list
     */
    public List<Vm> getVmList() {
        return vmList;
    }
}

