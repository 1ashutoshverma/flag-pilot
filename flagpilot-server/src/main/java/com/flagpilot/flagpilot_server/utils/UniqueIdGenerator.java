package com.flagpilot.flagpilot_server.utils;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import com.flagpilot.flagpilot_server.entity.UserEntity;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

import java.io.Serializable;

public class UniqueIdGenerator
        implements IdentifierGenerator {

    private final char[] validChars =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
                    .toCharArray();

    @Override
    public Serializable generate(
            SharedSessionContractImplementor session,
            Object object
    ) {

        if (object instanceof UserEntity) {

            return generateId(
                    "usr",
                    16
            );
        }

        return generateId(
                "id",
                14
        );
    }

    private String generateId(
            String prefix,
            int length
    ) {

        return prefix + "_" +
                NanoIdUtils.randomNanoId(
                        NanoIdUtils.DEFAULT_NUMBER_GENERATOR,
                        validChars,
                        length
                );
    }
}