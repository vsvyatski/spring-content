package org.springframework.content.commons.store.factory.stores;

import org.springframework.content.commons.store.ContentStore;
import org.springframework.context.annotation.Profile;

import java.net.URI;

/**
 * Store marker for profile scanning tests; instances are proxy-backed store beans, not compile-time impl classes.
 */
@Profile(StoreCandidateProfiles.CONTENT)
public interface ProfileScopedContentUriStore extends ContentStore<Object, URI> {
}
