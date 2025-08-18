package com.access.productInventoryTracker;

import com.access.productInventoryTracker.repository.ProductRepository;
import com.access.productInventoryTracker.seed.DevDataLoader;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * Covers both branches in the dev data loader:
 *  - when repository is empty -> seed
 *  - when repository has data -> skip
 */
class DevDataLoaderTest {

    /**
     * When repository is empty, seeding should occur.
     */
    @Test
    void run_seeds_whenEmpty() throws Exception {
        var repo = mock(ProductRepository.class);
        when(repo.count()).thenReturn(0L);

        var loader = new DevDataLoader(repo);
        loader.run(); // CommandLineRunner: args are optional

        verify(repo, atLeastOnce()).saveAll(anyList());
    }

    /**
     * When repository is not empty, seeding should be skipped.
     */
    @Test
    void run_skips_whenNotEmpty() throws Exception {
        var repo = mock(ProductRepository.class);
        when(repo.count()).thenReturn(3L);

        var loader = new DevDataLoader(repo);
        loader.run();

        verify(repo, never()).saveAll(anyList());
        verify(repo, never()).save(any());
    }
}
