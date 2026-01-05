package mini.projectt.BusReservation.dto;

public class FieldChangeDTO {

    private Object oldValue;
    private Object newValue;

    public FieldChangeDTO(Object oldValue, Object newValue) {
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    public Object getOldValue() {
        return oldValue;
    }

    public Object getNewValue() {
        return newValue;
    }
}
