package org.msominj.mycaller.contacts;

import jakarta.validation.constraints.NotNull;

public record ConsentRequest(@NotNull Boolean granted) {
}
