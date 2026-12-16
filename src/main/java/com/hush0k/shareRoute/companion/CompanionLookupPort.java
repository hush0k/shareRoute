package com.hush0k.shareRoute.companion;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface CompanionLookupPort {

    /** Status (PENDING / ACCEPTED / REJECTED) per join request id; requests that no longer exist are absent. */
    Map<UUID, String> requestStatuses(Collection<UUID> requestIds);
}
