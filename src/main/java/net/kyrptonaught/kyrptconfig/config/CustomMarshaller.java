// SPDX-License-Identifier: MIT
// Copyright (c) 2019 kyrptonaught, 2024 Haocen2004, 2025 MoRanpcy, 2025 EnderPhantomWing

package net.kyrptonaught.kyrptconfig.config;

import lib.blue.endless.jankson.JsonElement;
import lib.blue.endless.jankson.api.DeserializationException;
import lib.blue.endless.jankson.impl.MarshallerImpl;
import lib.blue.endless.jankson.magic.TypeMagic;

public class CustomMarshaller extends MarshallerImpl {

    public JsonElement serialize(Object obj) {
        if (obj instanceof CustomSerializable customSerializable) {
            return customSerializable.toJson(this);
        }
        return super.serialize(obj);
    }

    public JsonElement serializeNonCustom(Object obj) {
        return super.serialize(obj);
    }

    public CustomSerializable marshallCustomSerializable(Class<CustomSerializable> clazz, CustomSerializable originalObject, JsonElement elem) throws DeserializationException {
        return originalObject.fromJson(this, elem, clazz);
    }

    public <T> T marshallNonCustom(Class<T> clazz, JsonElement elem, boolean failFast) throws DeserializationException {
        return super.marshall(clazz, elem, failFast);
    }

    /**
     * Routes {@link CustomSerializable} types through their own (de)serialization instead of letting Jankson reflect
     * over their fields. This matters on a dedicated server: reflecting over e.g. CustomKeyBinding would try to resolve
     * its client-only parsedKey field and blow up with NoClassDefFoundError.
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T marshall(Class<T> clazz, JsonElement elem, boolean failFast) throws DeserializationException {
        if (CustomSerializable.class.isAssignableFrom(clazz)) {
            T result = TypeMagic.createAndCast(clazz, failFast);
            if (result == null) return null;
            return (T) marshallCustomSerializable((Class<CustomSerializable>) clazz, (CustomSerializable) result, elem);
        }
        return super.marshall(clazz, elem, failFast);
    }
}
