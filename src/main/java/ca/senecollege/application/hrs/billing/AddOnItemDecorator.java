package ca.senecollege.application.hrs.billing;

import ca.senecollege.application.hrs.AddOn;

public class AddOnItemDecorator extends AddOnBillDecorator {

    private final AddOn addOn;

    public AddOnItemDecorator(BillComponent wrapped, AddOn addOn) {
        super(wrapped);
        this.addOn = addOn;
    }

    @Override
    public double getCost() {
        return wrapped.getCost() + addOn.getPrice();
    }
}
