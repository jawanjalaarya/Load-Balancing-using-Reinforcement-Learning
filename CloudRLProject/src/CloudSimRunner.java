import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;
import java.util.*;

public class CloudSimRunner {
    public static void main(String[] args) throws Exception {
        CloudSim.init(1, Calendar.getInstance(), false);

        Datacenter dc = createDatacenter("MainDatacenter");

        int numVMs = 5;
        RLBroker broker = new RLBroker("RL_Broker", numVMs);
        int brokerId = broker.getId();

        List<Vm> vmlist = new ArrayList<>();
        for (int i = 0; i < numVMs; i++) {
            vmlist.add(new Vm(i, brokerId, 500, 1, 512, 1000, 10000, "Xen", new CloudletSchedulerTimeShared()));
        }
        broker.submitVmList(vmlist);

        List<Cloudlet> cloudletList = new ArrayList<>();
        for (int i = 0; i < 50; i++) { // Increased to 50 tasks for better distribution
            Cloudlet task = new Cloudlet(i, 20000, 1, 300, 300, new UtilizationModelFull(), new UtilizationModelFull(), new UtilizationModelFull());
            task.setUserId(brokerId);
            cloudletList.add(task);
        }
        broker.submitCloudletList(cloudletList);

        CloudSim.startSimulation();
        List<Cloudlet> results = broker.getCloudletReceivedList();
        CloudSim.stopSimulation();

        System.out.println("\n======= FINAL RL LOAD BALANCING RESULTS =======");
        System.out.println("Task\tVM ID\tStatus\t\tFinish Time");
        
        // Sort results by Task ID for clarity
        results.sort(Comparator.comparingInt(Cloudlet::getCloudletId));
        
        for (Cloudlet c : results) {
            System.out.println(c.getCloudletId() + "\t" + c.getVmId() + "\tSUCCESS\t\t" + String.format("%.2f", c.getFinishTime()));
        }
        System.out.println("===============================================");
    }

    private static Datacenter createDatacenter(String name) throws Exception {
        List<Host> hostList = new ArrayList<>();
        List<Pe> peList = new ArrayList<>();
        peList.add(new Pe(0, new PeProvisionerSimple(5000))); 

        hostList.add(new Host(0, new RamProvisionerSimple(4096), new BwProvisionerSimple(20000), 1000000, peList, new VmSchedulerTimeShared(peList)));

        DatacenterCharacteristics characteristics = new DatacenterCharacteristics("x86", "Linux", "Xen", hostList, 10.0, 3.0, 0.05, 0.1, 0.1);
        return new Datacenter(name, characteristics, new VmAllocationPolicySimple(hostList), new LinkedList<>(), 0);
    }
}