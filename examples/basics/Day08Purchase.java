public class Day08Purchase {
    enum Status { DRAFT, SUBMITTED }

    static final class Purchase {
        private final String title;
        private Status status = Status.DRAFT;

        Purchase(String title) {
            if (title == null || title.isBlank()) {
                throw new IllegalArgumentException("标题不能为空");
            }
            this.title = title.strip();
        }

        String title() {
            return title;
        }

        Status status() {
            return status;
        }

        void submit() {
            if (status != Status.DRAFT) {
                throw new IllegalStateException("只有草稿可以提交");
            }
            status = Status.SUBMITTED;
        }
    }

    public static void main(String[] args) {
        Purchase first = new Purchase("离心管");
        Purchase second = new Purchase("移液枪");
        first.submit();
        System.out.println(first.title() + " " + first.status());
        System.out.println(second.title() + " " + second.status());
    }
}
