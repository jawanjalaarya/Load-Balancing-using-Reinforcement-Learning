import org.cloudbus.cloudsim.DatacenterBroker;
import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.Vm;
import java.util.List;

public class RLBroker extends DatacenterBroker {
    private RLAgent agent;

    public RLBroker(String name, int numVMs) throws Exception {
        super(name);
        this.agent = new RLAgent(10, numVMs);
    }

    @Override
    protected void submitCloudlets() {
        List<Cloudlet> cloudlets = getCloudletList();
        List<Vm> vms = getVmsCreatedList();
        int numVmsCreated = vms.size();

        for (Cloudlet cl : cloudlets) {
            int state = cl.getCloudletId() % 10;
            int vmIndex = agent.getBestVM(state);
            
            if (vmIndex >= numVmsCreated) vmIndex = 0;

            Vm targetVm = vms.get(vmIndex);
            bindCloudletToVm(cl.getCloudletId(), targetVm.getId());

            // Reward logic: higher MIPS = higher reward
            double reward = (targetVm.getMips() / 100.0);
            agent.update(state, vmIndex, reward, state);
        }
        super.submitCloudlets();
    }
}