/**
 * Shared service interfaces (approved in OD-1) and their in-memory stubs in {@code service.stub}.
 *
 * <p>Spine-owned. Limbs compile against these interfaces only. A limb that needs a method that does not
 * exist proposes it (Rule 4 of SPINE_PRD.md, {@code CMD: CHECK_IMPACT}); the Lead Developer approves it and
 * logs it under Spine Extensions. Never add helper classes inside UI views to get around a missing method.
 */
package com.classattendance.service;
