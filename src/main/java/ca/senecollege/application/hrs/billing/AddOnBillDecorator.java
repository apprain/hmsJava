package ca.senecollege.application.hrs.billing;

public abstract class AddOnBillDecorator implements BillComponent {

    protected final BillComponent wrapped;

    public AddOnBillDecorator(BillComponent wrapped) {
        this.wrapped = wrapped;
    }
}
