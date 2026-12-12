package Models;

    public record NewRequestData(
            String title,
            String description,
            String inputDate,
            String category,
            Priority priority,
            boolean isEmergency
    ) {
        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private String title = "Issue Title";
            private String description = "Valid test request for something happened on the road in this city";
            private String inputDate = "11/10/2026";
            private String category = "Roads & Infrastructure";
            private Priority priority = Priority.HIGH;
            private boolean isEmergency = false;

            public Builder title(String title) {
                this.title = title;
                return this;
            }

            public Builder description(String description) {
                this.description = description;
                return this;
            }

            public Builder inputDate(String inputDate) {
                this.inputDate = inputDate;
                return this;
            }

            public Builder category(String category) {
                this.category = category;
                return this;
            }

            public Builder priority(Priority priority) {
                this.priority = priority;
                return this;
            }

            public Builder isEmergency(boolean isEmergency) {
                this.isEmergency = isEmergency;
                return this;
            }

            public NewRequestData build() {
                return new NewRequestData(title, description, inputDate, category, priority, isEmergency);
            }
        }
    }