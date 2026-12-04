package org.springframework.content.commons.store.factory.stores;

import org.springframework.content.commons.store.AssociativeStore;
import org.springframework.context.annotation.Profile;

import java.net.URI;

/**
 * Store marker for profile scanning tests; instances are proxy-backed store beans, not compile-time impl classes.
 */
@Profile(StoreCandidateProfiles.ASSOCIATIVE)
public interface ProfileScopedAssociativeUriStore extends AssociativeStore<Object, URI> {
}
