import java.util.Date;

public class Repair {

    private int repairId, ownerId, carId, cost;
    private Date repairDate;
    private String description;

    public Repair(int repairId, int ownerId, int carId, Date repairDate, String description, int cost) {
        this.repairId = repairId;
        this.ownerId = ownerId;
        this.carId = carId;
        this.repairDate = repairDate;
        this.description = description;
        this.cost = cost;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public int getCarId() {
        return carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public int getCost() {
        return cost;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public Date getRepairDate() {
        return repairDate;
    }

    public void setRepairDate(Date repairDate) {
        this.repairDate = repairDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
