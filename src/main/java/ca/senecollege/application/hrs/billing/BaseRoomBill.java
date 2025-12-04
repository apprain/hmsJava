package ca.senecollege.application.hrs.billing;

public class BaseRoomBill implements BillComponent {

    private final double base;

    public BaseRoomBill(double base) {
        this.base = base;
    }

    @Override
    public double getCost() {
        return base;
    }
}
