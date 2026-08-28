/** Defines an audit capability independent of the payment class hierarchy. */
public interface Auditable {
    String reference();

    String auditCategory();

    default String auditEntry() {
        return auditCategory() + ":" + reference();
    }
}