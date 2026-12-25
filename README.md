# Vestio Common

Plain Java entities, enums, event envelopes and IAM-signed AppSync publishing shared by Vestio applications. No Spring dependency or repositories are included.

Artifact: `com.vestio:vestio-common`. Java 25. The checked-in default version in
`gradle.properties` is `2.0.0`; release workflows supply the calculated version.
The sibling backend currently declares `2.2.0`. Check release/package availability
before consuming a version; use a Gradle composite build for local coordinated work.

## Shared model

- `Notification`: persisted entity with `id`, `userId`, `type` (`NotificationType`), JSON `payload`, optional `listingId`, `readAt`, and `createdAt`.
- `NotificationType`: includes listing lifecycle events, store invitation events, and `offer-sent`, `offer-accepted`, `offer-refused`; legacy offer create/update/delete values remain readable. JPA stores enum names.
- `Event<T>`: generic JSON envelope with `id`, `type` (`EventType`), typed `payload`, and `occurredAt`.
- `ChatEvent`: extends `Event<ChatEvent.Payload>`; its nested static payload record carries the saved message fields.
- `EventType`: `notification` or `chat`. Notification payloads contain the saved notification; chat events carry the concrete saved-message payload.
- `AppSyncEventsPublisher`: reusable HTTP publisher. Applications provide endpoint, region, Jackson mapper, AWS credentials provider and HTTP client.

Applications keep their own notification repositories, services and database migrations. There is no notification outbox. Services save and flush notifications, then call the publisher directly and await the result. Send failures propagate so the surrounding transaction can roll back.

```java
publisher.dispatchNotificationEvent(savedNotification).join();
// Other event payloads use the same envelope:
publisher.dispatchEvent(event, userId).join();
```

Notification events route to `/notifications/<userId>`; chat events route to `/chat/<userId>`. The endpoint must be an HTTPS AppSync Events `/event` URL. IAM signing and response validation are handled by the publisher. Notification event IDs match persisted notification IDs.

## Build and release

Run `./gradlew build generatePomFileForMavenJavaPublication`. Tests cover JSON contracts, optional listing IDs, persistence, request signing and publication failures. The build rejects Spring runtime dependencies.

Pushes and merges to `main` run verification, calculate the next semantic version, publish JAR/sources/Javadoc to GitHub Packages and create the matching `v*` tag after successful publication. Pull requests run verification only. CI supplies `GITHUB_TOKEN` with package write access. Maven versions are immutable.

Consume from `https://maven.pkg.github.com/vestyy-app/shared-core` using `gpr.user` and `gpr.key` in user-level Gradle properties, or `GITHUB_ACTOR` and `GITHUB_TOKEN`. Download tokens need `read:packages` and package access.

## Offer notifications

`NotificationType.OFFER_SENT` serializes as `offer-sent`. `OfferSentNotificationPayload`
defines the map keys `offerId`, `amount` (numeric), `senderId`, `senderName` and
`listingTitle`. The notification recipient is the listing owner; `listingId`
remains on the notification entity. The outer event type stays `notification`.
Older offer enum values are retained so existing inbox rows remain readable.
The canonical wire fixture is `contracts/offer-sent-event.json`.

## Typed notification payloads

Every payload class implements `NotificationPayload`. `OfferSentNotificationPayload` and
`ListingNotificationPayload` are provided by common. `payload.toMap(objectMapper)`
uses the application's configured Jackson mapper; payload classes do not maintain
manual field maps or create their own mappers. Consumer notification services
accept `NotificationPayload`, while the JPA entity and wire envelope retain JSON
maps. Optional fields, annotations and nested objects use normal Jackson behavior.
`NotificationCreated` and internal dispatchers are removed; consumers call the
shared AppSync publisher directly after saving and flushing their notification.

## Timestamp contract

All notification and event timestamps use `Instant` and ISO 8601 UTC strings ending in `Z`. Consumers must migrate timestamp columns to `TIMESTAMP WITH TIME ZONE` before using this version. This changes the Java notification timestamp getters, setters and builder arguments from `LocalDateTime` to `Instant`. Calendar dates remain date-only.

## Offer acceptance

`NotificationType.OFFER_ACCEPTED` serializes as `offer-accepted`. `OfferAcceptedNotificationPayload` contains `offerId`, `chatId`, numeric `amount`, `currency`, `ownerName`, `buyerName` and `listingTitle`. The notification is addressed to the buyer; the backend uses the same payload for the initial chat system message.

## Typed chat events

`ChatEvent` uses `type: "chat"` and a concrete `ChatEvent.Payload` record with `id`, `chatId`, nullable `senderId`, nullable `content`, `system`, nullable `systemType`, nullable JSON `params`, and UTC `createdAt`. These keys match the backend `MessageDto`. The event ID is the persisted message ID. `new ChatEvent(payload)` supplies the envelope timestamp; its JSON constructor also validates the type and matching IDs.

Publish through `publisher.dispatchEvent(chatEvent, userId)` using the existing `/chat/<userId>` channel. Deserialize a chat event with `ChatEvent.class` to retain the concrete payload type. Notification factories and their JSON shape remain compatible. Version 0.7.0 changes `Event` from a record to a generic base class; consumers must rebuild, use `Event<?>` for unknown payload types, and `new Event<>(...)` for generic construction. The notification factory still copies its map payload defensively.

## Rejected listing content

`ListingStatus.REJECTED_CONTENT` identifies listings refused by image moderation.
The image Lambda persists this terminal result without retrying confirmed violations.
The backend includes these listings only in their owner's lists and Pending feed;
public browsing and listing details continue to require `AVAILABLE`.
The frontend displays a refusal badge and a placeholder without requesting listing photos.

This status is introduced in `0.9.0` (latest preceding published tag: `v0.8.0`).
Publish common first, then deploy consumers that understand the status before the
Lambda starts writing it. AWS service and database errors remain retryable.

## Shared API exceptions

Version 1.0.0 exposes framework-independent exceptions in `com.vestio.common.error`:
`ApiException`, `BadRequestException`, `UnauthorizedException`, `ForbiddenException`,
`ResourceNotFoundException`, `ResourceAlreadyExistsException`, and `InternalException`.
They carry a numeric HTTP status, an `ErrorCode`, a message and an optional cause.
No Spring libraries or exception handlers are included. Each consuming app owns its
transport handler and response model; domain-specific error codes stay in the app.

Application error enums implement the shared `ErrorCode` interface. Java enum `name()`
already satisfies its contract:

```java
enum ShopError implements ErrorCode { ERR_SHOP_NOT_FOUND }

throw new ResourceNotFoundException(ShopError.ERR_SHOP_NOT_FOUND, "Shop not found");
```

Constructors accepting only a message use `CommonErrorCode` defaults. Custom failures
can extend `ApiException` or supply their own error code to a typed exception. A Spring
MVC app can handle `ApiException` in its own `@RestControllerAdvice`, use
`exception.getStatus()` for the response status and `exception.getErrorCode().name()`
for the wire error code. Applications should mask internal failure messages in HTTP
responses and log the exception with its cause.

## Store invitations (2.0.0)

`StoreInvitationCreatedEvent` captures the invitation email delivery snapshot, including a nullable recipient user ID for addresses without accounts. `StoreInvitationNotificationPayload` is the shared typed notification payload for `store-invitation-sent` and `store-invitation-responded`. The current invitation role is `MANAGER`; legacy `EDITOR` input is normalized to `MANAGER` for compatibility with pre-migration messages. Invitation states are only `PENDING`, `ACCEPTED`, and `DECLINED`. These notifications use the existing `notification` envelope and `/notifications/<userId>` channel. Applications own invitations, authorization, and delivery listeners.

### Type naming in 2.0.0

Concrete events use the `Event` suffix (`ChatEvent`, `StoreInvitationCreatedEvent`, `StoreInvitationRespondedEvent`). Notification payloads use `NotificationPayload` (`ListingNotificationPayload`, `OfferSentNotificationPayload`, `OfferAcceptedNotificationPayload`, `StoreInvitationNotificationPayload`). The generic envelope remains `Event<T>` and the persisted entity remains `Notification`. This release changes Java class/import names; JSON event type values, payload fields, channels and database mappings stay compatible. Rebuild consumers against 2.0.0.

## Offer refusal

`NotificationType.OFFER_REFUSED` serializes as `offer-refused`.
`OfferRefusedNotificationPayload` carries `offerId`, positive numeric `amount`,
three-letter `currency`, `ownerName` (the store name for a store listing) and
`listingTitle`. It is addressed only to the buyer who sent the offer, with the
listing ID on the notification. The web action opens Sent offers; refusal does
not create a chat. Repeat refusals do not duplicate the notification, and a
publication failure rolls back the refusal so it can be retried.

This is a local contract change. Release common and coordinate the backend/web
rollout; local checks can use `--include-build ../shared-core`. Checked-in
consumer versions are unchanged.

## Store-member removal

`NotificationType.STORE_MEMBER_REMOVED` serializes as `store-member-removed`.
`StoreMemberRemovedNotificationPayload` contains the store UUID and display name.
It is addressed to the removed user through the existing private notification
channel and remains readable after access or the store itself is gone. Applications
own authorization and membership removal; this event grants no access.

## Sold listings

`NotificationType.LISTING_SOLD` serializes as `listing-sold`.
`ListingSoldNotificationPayload` contains only `listingTitle`; the listing ID stays
on the notification entity (`listingId`). A non-null title is required. The backend
emits it once when an `AVAILABLE` listing transitions to `SOLD`, addressed to
deduplicated recipients with pending/accepted offers or favorites (excluding the
acting user and listing owner, capped by the application). Relisting emits no
sold notification and repeats emit none. This is a local contract change: release
common and coordinate the backend rollout, and use `--include-build ../shared-core`
for local checks. Checked-in consumer versions are unchanged.
