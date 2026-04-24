import java.util.Random;

public class RLAgent {
    private double[][] qTable;
    private int numVMs;
    private double alpha = 0.1; 
    private double gamma = 0.9; 
    private double epsilon = 0.3; // 30% chance to explore ensures all VMs are tried
    private Random random = new Random();

    public RLAgent(int numStates, int numVMs) {
        this.numVMs = numVMs;
        this.qTable = new double[numStates][numVMs];
    }

    public int getBestVM(int state) {
        if (random.nextDouble() < epsilon) {
            return random.nextInt(numVMs); 
        }

        int bestVM = 0;
        for (int i = 0; i < numVMs; i++) {
            if (qTable[state][i] > qTable[state][bestVM]) {
                bestVM = i;
            }
        }
        return bestVM;
    }

    public void update(int state, int action, double reward, int nextState) {
        double maxNextQ = qTable[nextState][0];
        for (int i = 1; i < numVMs; i++) {
            if (qTable[nextState][i] > maxNextQ) maxNextQ = qTable[nextState][i];
        }
        qTable[state][action] += alpha * (reward + gamma * maxNextQ - qTable[state][action]);
    }
}