package com.hush0k.shareRoute.route.internal.inflation;

import java.util.UUID;

/**
 * @param lastId  id of the last route in the batch (cursor for the next one); null if the batch was empty
 * @param updated routes whose prices were changed
 * @param skipped routes with nothing to adjust (no region)
 * @param failed  routes left untouched because no inflation data was available; retried on the next run
 */
record BatchResult(UUID lastId, int processed, int updated, int skipped, int failed) {
}
