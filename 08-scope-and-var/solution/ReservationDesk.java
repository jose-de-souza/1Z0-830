// expect: output
// > WEB->WH-EAST PARTIAL 3 [1,2,3]
// > APP->WH-EAST RESERVED 2 [1,2]
// > WEB->WH-EAST OUT_OF_STOCK 0 []
// > APP->WH-EAST INVALID 0 []
/** Model solution of the practice lab. */
public class ReservationDesk {
    private final String warehouse;

    ReservationDesk(String warehouse) {
        this.warehouse = warehouse;
    }

    String reserve(String channel, int requested, int available) {
        final int reserved;
        String status;

        if (requested <= 0) {
            reserved = 0;
            status = "INVALID";
        } else if (available >= requested) {
            reserved = requested;
            status = "RESERVED";
        } else {
            var partial = Math.max(available, 0);
            reserved = partial;
            status = partial == 0 ? "OUT_OF_STOCK" : "PARTIAL";
        }

        var boxes = "";
        for (var box = 1; box <= reserved; box++) {
            var separator = boxes.isEmpty() ? "" : ",";
            boxes += separator + box;
        }

        var warehouse = channel + "->" + this.warehouse;
        return warehouse + " " + status + " " + reserved + " [" + boxes + "]";
    }

    public static void main(String[] args) {
        var desk = new ReservationDesk("WH-EAST");
        System.out.println(desk.reserve("WEB", 5, 3));
        System.out.println(desk.reserve("APP", 2, 8));
        System.out.println(desk.reserve("WEB", 1, -4));
        System.out.println(desk.reserve("APP", 0, 8));
    }
}
