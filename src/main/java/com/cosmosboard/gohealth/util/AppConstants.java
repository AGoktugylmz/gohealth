package com.cosmosboard.gohealth.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

public final class AppConstants {
    public static final String TOKEN_HEADER = "Authorization";

    public static final String TOKEN_TYPE = "Bearer";

    public static final String RESOURCES_PATH = "src/main/resources";

    public static final String PICTURES_PATH = "pictures";

    public static final String AVATARS_PATH = String.format("%s/avatars", PICTURES_PATH);

    public static final int AVATAR_SIZE = 620;

    public static final int RANDOM_FILENAME_LENGTH = 32;

    public static final int EMAIL_ACTIVATION_TOKEN_LENGTH = 64;

    public static final int GSM_ACTIVATION_TOKEN_LENGTH = 6;

    public static final String DATE_FORMAT = "yyyy-MM-dd";

    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss";

    private AppConstants() {
    }

    @Getter
    @AllArgsConstructor
    public enum EntitySortEnum {
        UP,
        DOWN
    }

    @Getter
    @AllArgsConstructor
    public enum RoleEnum {
        USER,
        CONSULTANT,
        ADMIN;

        public static RoleEnum getByName(String name) {
            for (RoleEnum item : RoleEnum.values()) {
                if (item.name().equalsIgnoreCase(name)) {
                    return item;
                }
            }
            throw new IllegalArgumentException(String.format("Invalid role: %s", name));
        }
    }

    @Getter
    @AllArgsConstructor
    public enum GenderEnum {
        MALE,
        FEMALE,
        OTHER;

        public static GenderEnum getByName(String name) {
            for (GenderEnum item : GenderEnum.values()) {
                if (item.name().equalsIgnoreCase(name)) {
                    return item;
                }
            }
            throw new IllegalArgumentException(String.format("Invalid gender: %s", name));
        }
    }

    @Getter
    @AllArgsConstructor
    public enum DemandStatusEnum {
        WAITING,
        APPROVED,
        REJECTED,
        CANCELLED_REQUESTED,
        CANCELLED,
        FINISHED;

        public static DemandStatusEnum getByName(String name) {
            for (DemandStatusEnum item : DemandStatusEnum.values()) {
                if (item.name().equalsIgnoreCase(name)) {
                    return item;
                }
            }
            throw new IllegalArgumentException(String.format("Invalid demand status: %s", name));
        }
    }

    @Getter
    @AllArgsConstructor
    public enum OfferStatusEnum {
        WAITING,
        ACCEPTED,
        REJECTED,
        CANCELLED,
        COMPLETED,
        FINISHED;

        public static OfferStatusEnum getByName(String name) {
            for (OfferStatusEnum item : OfferStatusEnum.values()) {
                if (item.name().equalsIgnoreCase(name)) {
                    return item;
                }
            }
            throw new IllegalArgumentException(String.format("Invalid operation status : %s", name));
        }

        public static OfferStatusEnum getByNameOptional(String name) {
            try {
                return getByName(name);
            }catch (IllegalArgumentException exception) {
                return null;
            }
        }
    }

    @Getter
    @AllArgsConstructor
    public enum OfferConversationStatusEnum {
        UNREAD,
        READ
    }

    @Getter
    @AllArgsConstructor
    public enum NotificationTypeEnum {
        GENERAL,
        DEMAND,
        OFFER
    }

    @Getter
    @AllArgsConstructor
    public enum NotificationStatusEnum {
        UNREAD,
        READ
    }

    @Getter
    @AllArgsConstructor
    public enum CompanyStatusEnum {
        WAITING,
        APPROVED,
        REJECTED;

        public static CompanyStatusEnum getByName(String name) {
            for (CompanyStatusEnum item : CompanyStatusEnum.values()) {
                if (item.name().equalsIgnoreCase(name)) {
                    return item;
                }
            }
            throw new IllegalArgumentException(String.format("Invalid demand status: %s", name));
        }
    }

    @Getter
    public enum CompanyOperationEnum {
        ASSIGN,
        UNASSIGN,
        UPDATE;

        public static CompanyOperationEnum getByName(String name) {
            for (CompanyOperationEnum item : CompanyOperationEnum.values()) {
                if (item.name().equalsIgnoreCase(name)) {
                    return item;
                }
            }
            throw new IllegalArgumentException(String.format("Invalid operation : %s", name));
        }
    }
}