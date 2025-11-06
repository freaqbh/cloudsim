package cloudsimExamplePackage;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.Vm;
import java.util.List;
import java.util.Scanner;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.FileNotFoundException;

/**
 * Main class untuk membandingkan performa antara HEFT Scheduler dan Default Scheduler
 */
public class HEFTComparison {
    
	public static void main(String[] args) {

	    // --- TAHAP 1: INTERAKSI DENGAN PENGGUNA (Output ke Konsol) ---

	    System.out.println("=======================================================");
	    System.out.println("  HEFT vs Default Scheduler Comparison in CloudSim");
	    System.out.println("=======================================================\n");

	    // Dataset paths
	    String[] datasets = {
	        "dataset/randomSimple/RandSimple1000.txt",
	        "dataset/randomSimple/RandSimple2000.txt",
	        "dataset/randomSimple/RandSimple3000.txt",
	        "dataset/randomSimple/RandSimple4000.txt",
	        "dataset/randomSimple/RandSimple5000.txt",
	        "dataset/randomSimple/RandSimple6000.txt",
	        "dataset/randomSimple/RandSimple7000.txt",
	        "dataset/randomSimple/RandSimple8000.txt",
	        "dataset/randomSimple/RandSimple9000.txt",
	        "dataset/randomSimple/RandSimple10000.txt"
	    };

	    // Simpan System.out asli (konsol) untuk pesan terakhir
	    PrintStream console = System.out;

	    // Array untuk menyimpan dataset mana yang akan dijalankan
	    String[] datasetsToRun;

	    // Interactive mode atau batch mode
	    Scanner scanner = new Scanner(System.in);
	    System.out.println("Pilih mode:");
	    System.out.println("1. Single Dataset Test (pilih satu dataset)");
	    System.out.println("2. All Datasets Test (test semua dataset)");
	    System.out.print("Pilihan Anda (1 atau 2): ");

	    String choice = scanner.nextLine().trim();

	    if (choice.equals("1")) {
	        // Single dataset mode
	        System.out.println("\nPilih dataset:");
	        for (int i = 0; i < datasets.length; i++) {
	            System.out.println((i + 1) + ". " + datasets[i]);
	        }
	        System.out.print("Pilihan Anda (1-10): ");

	        int datasetChoice = Integer.parseInt(scanner.nextLine().trim()) - 1;

	        if (datasetChoice >= 0 && datasetChoice < datasets.length) {
	            // Kita hanya akan menjalankan satu dataset ini
	            datasetsToRun = new String[]{ datasets[datasetChoice] };
	        } else {
	            System.out.println("Pilihan tidak valid!");
	            scanner.close();
	            return; // Keluar dari program
	        }

	    } else if (choice.equals("2")) {
	        // All datasets mode, kita akan jalankan semua
	        datasetsToRun = datasets;
	    } else {
	        System.out.println("Pilihan tidak valid!");
	        scanner.close();
	        return; // Keluar dari program
	    }

	    // --- TAHAP 2: SETUP LOGGING (Mulai alihkan output ke file) ---

	    try {
	        // 'true' berarti append (tambahkan), jika file sudah ada
	        FileOutputStream fileout = new FileOutputStream("output.log", true);
	        PrintStream logstream = new PrintStream(fileout);
	        
	        // SEKARANG baru alihkan output ke file log
	        System.setOut(logstream);
	        
	        console.println("\nInput diterima. Memulai simulasi...");
	        console.println("Output simulasi akan ditulis ke 'output.log'.");

	    } catch (FileNotFoundException e) {
	        e.printStackTrace();
	        scanner.close();
	        return; // Gagal buat log, keluar
	    }

	    // --- TAHAP 3: EKSEKUSI SIMULASI (Output ke File Log) ---

	    System.out.println("\n" + "=".repeat(80));
	    System.out.println("SIMULASI DIMULAI PADA: " + new java.util.Date());
	    System.out.println("MODE: " + (choice.equals("1") ? "Single Dataset" : "All Datasets"));
	    System.out.println("=".repeat(80));

	    // Jalankan simulasi berdasarkan dataset yang sudah dipilih
	    for (String dataset : datasetsToRun) {
	        File file = new File(dataset);
	        if (file.exists()) {
	            if (datasetsToRun.length > 1) { // Cetak header jika mode 'All'
	                System.out.println("\n" + "=".repeat(80));
	                System.out.println("Testing: " + dataset);
	                System.out.println("=".repeat(80));
	            }
	            runComparison(dataset); // Output dari method ini akan ke log
	            System.out.println("\n");
	        } else {
	            System.out.println("Dataset tidak ditemukan: " + dataset);
	        }
	    }

	    System.out.println("\n" + "=".repeat(80));
	    System.out.println("Semua test selesai!");
	    System.out.println("SIMULASI SELESAI PADA: " + new java.util.Date());
	    System.out.println("=".repeat(80) + "\n\n");

	    scanner.close();
	    
	    // Kembalikan output ke console dan beri pesan selesai
	    System.setOut(console);
	    System.out.println("\nSimulasi selesai. Hasil telah disimpan di 'output.log'.");
	}
	
	
    /**
     * Menjalankan perbandingan antara HEFT dan Default Scheduler untuk satu dataset
     */
    private static void runComparison(String datasetPath) {
        System.out.println("\n>>> Memulai simulasi untuk: " + datasetPath);
        
        // Verify dataset exists
        File file = new File(datasetPath);
        if (!file.exists()) {
            System.out.println("ERROR: Dataset tidak ditemukan: " + datasetPath);
            return;
        }
        
        try {
            // Run HEFT Simulation
            System.out.println("\n" + "=".repeat(80));
            System.out.println("SIMULASI 1: DENGAN HEFT SCHEDULER");
            System.out.println("=".repeat(80));
            
            HEFTSimulation heftSim = new HEFTSimulation();
            List<Cloudlet> heftResults = heftSim.runSimulation(datasetPath);
            
            if (heftResults != null && !heftResults.isEmpty()) {
                // Print sample results (first 10 cloudlets)
                System.out.println("\nSample Results (first 10 cloudlets):");
                for (int i = 0; i < Math.min(10, heftResults.size()); i++) {
                    Cloudlet c = heftResults.get(i);
                    System.out.printf("Cloudlet %d: VM=%d, ExecTime=%.2f, FinishTime=%.2f\n",
                        c.getCloudletId(), c.getVmId(), c.getActualCPUTime(), c.getFinishTime());
                }
                
                // Calculate and print metrics
                MetricsCalculator.printMetrics(
                    "HEFT SCHEDULER",
                    heftResults,
                    heftSim.getVmList(),
                    heftSim.getTotalHosts(),
                    heftSim.getPowerPerHost()
                );
            } else {
                System.out.println("ERROR: HEFT Simulation tidak menghasilkan output!");
            }
            
            // Small delay between simulations
            Thread.sleep(1000);
            
            // Run Default Simulation
            System.out.println("\n" + "=".repeat(80));
            System.out.println("SIMULASI 2: TANPA HEFT (DEFAULT SCHEDULER)");
            System.out.println("=".repeat(80));
            
            DefaultSimulation defaultSim = new DefaultSimulation();
            List<Cloudlet> defaultResults = defaultSim.runSimulation(datasetPath);
            
            if (defaultResults != null && !defaultResults.isEmpty()) {
                // Print sample results (first 10 cloudlets)
                System.out.println("\nSample Results (first 10 cloudlets):");
                for (int i = 0; i < Math.min(10, defaultResults.size()); i++) {
                    Cloudlet c = defaultResults.get(i);
                    System.out.printf("Cloudlet %d: VM=%d, ExecTime=%.2f, FinishTime=%.2f\n",
                        c.getCloudletId(), c.getVmId(), c.getActualCPUTime(), c.getFinishTime());
                }
                
                // Calculate and print metrics
                MetricsCalculator.printMetrics(
                    "DEFAULT SCHEDULER",
                    defaultResults,
                    defaultSim.getVmList(),
                    defaultSim.getTotalHosts(),
                    defaultSim.getPowerPerHost()
                );
            } else {
                System.out.println("ERROR: Default Simulation tidak menghasilkan output!");
            }
            
            // Print comparison summary
            if (heftResults != null && !heftResults.isEmpty() && 
                defaultResults != null && !defaultResults.isEmpty()) {
                printComparisonSummary(heftResults, defaultResults, heftSim, defaultSim);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("ERROR: " + e.getMessage());
        }
    }
    
    /**
     * Print comparison summary between HEFT and Default
     */
    private static void printComparisonSummary(
            List<Cloudlet> heftResults, 
            List<Cloudlet> defaultResults,
            HEFTSimulation heftSim,
            DefaultSimulation defaultSim) {
        
        System.out.println("\n" + "=".repeat(80));
        System.out.println("COMPARISON SUMMARY: HEFT vs DEFAULT");
        System.out.println("=".repeat(80));
        
        double heftMakespan = MetricsCalculator.calculateMakespan(heftResults);
        double defaultMakespan = MetricsCalculator.calculateMakespan(defaultResults);
        double makespanImprovement = ((defaultMakespan - heftMakespan) / defaultMakespan) * 100;
        
        double heftThroughput = MetricsCalculator.calculateThroughput(heftResults);
        double defaultThroughput = MetricsCalculator.calculateThroughput(defaultResults);
        double throughputImprovement = ((heftThroughput - defaultThroughput) / defaultThroughput) * 100;
        
        double heftAvgExecTime = MetricsCalculator.calculateAverageExecutionTime(heftResults);
        double defaultAvgExecTime = MetricsCalculator.calculateAverageExecutionTime(defaultResults);
        
        double heftImbalance = MetricsCalculator.calculateImbalanceDegree(heftResults);
        double defaultImbalance = MetricsCalculator.calculateImbalanceDegree(defaultResults);
        double imbalanceImprovement = ((defaultImbalance - heftImbalance) / defaultImbalance) * 100;
        
        double heftUtilization = MetricsCalculator.calculateResourceUtilization(heftResults, heftSim.getVmList());
        double defaultUtilization = MetricsCalculator.calculateResourceUtilization(defaultResults, defaultSim.getVmList());
        double utilizationImprovement = ((heftUtilization - defaultUtilization) / defaultUtilization) * 100;
        
        double heftEnergy = MetricsCalculator.calculateEnergyConsumption(heftResults, heftSim.getTotalHosts(), heftSim.getPowerPerHost());
        double defaultEnergy = MetricsCalculator.calculateEnergyConsumption(defaultResults, defaultSim.getTotalHosts(), defaultSim.getPowerPerHost());
        double energyImprovement = ((defaultEnergy - heftEnergy) / defaultEnergy) * 100;
        
        System.out.println("\nMetric Comparison:");
        System.out.println("-".repeat(80));
        System.out.printf("%-30s | %15s | %15s | %15s\n", "Metric", "HEFT", "Default", "Improvement");
        System.out.println("-".repeat(80));
        System.out.printf("%-30s | %15.2f | %15.2f | %14.2f%%\n", 
            "Makespan (seconds)", heftMakespan, defaultMakespan, makespanImprovement);
        System.out.printf("%-30s | %15.4f | %15.4f | %14.2f%%\n", 
            "Throughput (tasks/sec)", heftThroughput, defaultThroughput, throughputImprovement);
        System.out.printf("%-30s | %15.2f | %15.2f | %15s\n", 
            "Avg Execution Time (sec)", heftAvgExecTime, defaultAvgExecTime, "-");
        System.out.printf("%-30s | %15.4f | %15.4f | %14.2f%%\n", 
            "Imbalance Degree", heftImbalance, defaultImbalance, imbalanceImprovement);
        System.out.printf("%-30s | %14.2f%% | %14.2f%% | %14.2f%%\n", 
            "Resource Utilization", heftUtilization, defaultUtilization, utilizationImprovement);
        System.out.printf("%-30s | %15.2f | %15.2f | %14.2f%%\n", 
            "Energy Consumption (Joules)", heftEnergy, defaultEnergy, energyImprovement);
        System.out.println("-".repeat(80));
        
        System.out.println("\nKesimpulan:");
        if (makespanImprovement > 0) {
            System.out.printf("✓ HEFT mengurangi makespan sebesar %.2f%%\n", makespanImprovement);
        } else {
            System.out.printf("✗ HEFT tidak mengurangi makespan (%.2f%%)\n", makespanImprovement);
        }
        
        if (throughputImprovement > 0) {
            System.out.printf("✓ HEFT meningkatkan throughput sebesar %.2f%%\n", throughputImprovement);
        } else {
            System.out.printf("✗ HEFT tidak meningkatkan throughput (%.2f%%)\n", throughputImprovement);
        }
        
        if (imbalanceImprovement > 0) {
            System.out.printf("✓ HEFT mengurangi imbalance sebesar %.2f%%\n", imbalanceImprovement);
        } else {
            System.out.printf("✗ HEFT tidak mengurangi imbalance (%.2f%%)\n", imbalanceImprovement);
        }
        
        if (utilizationImprovement > 0) {
            System.out.printf("✓ HEFT meningkatkan resource utilization sebesar %.2f%%\n", utilizationImprovement);
        } else {
            System.out.printf("✗ HEFT tidak meningkatkan resource utilization (%.2f%%)\n", utilizationImprovement);
        }
        
        if (energyImprovement > 0) {
            System.out.printf("✓ HEFT mengurangi energy consumption sebesar %.2f%%\n", energyImprovement);
        } else {
            System.out.printf("✗ HEFT tidak mengurangi energy consumption (%.2f%%)\n", energyImprovement);
        }
        
        System.out.println("=".repeat(80));
    }
}

