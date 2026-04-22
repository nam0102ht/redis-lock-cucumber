Feature: Redis distributed lock
  The demo lock uses Redis SET NX PX so only one owner can hold a lock
  and the owner token is required to release it.

  Scenario: A held lock blocks a second owner until the first owner releases it
    Given lock "invoice-sync" is free
    When owner "worker-a" tries to acquire lock "invoice-sync" for 5000 milliseconds
    Then owner "worker-a" should acquire the lock
    And lock "invoice-sync" should be owned by "worker-a"
    When owner "worker-b" tries to acquire lock "invoice-sync" for 5000 milliseconds
    Then owner "worker-b" should not acquire the lock
    When owner "worker-a" releases lock "invoice-sync"
    Then owner "worker-a" should release the lock
    And lock "invoice-sync" should be free
    When owner "worker-b" tries to acquire lock "invoice-sync" for 5000 milliseconds
    Then owner "worker-b" should acquire the lock
    And lock "invoice-sync" should be owned by "worker-b"

  Scenario: A non-owner cannot release someone else's lock
    Given lock "billing-export" is free
    When owner "worker-a" tries to acquire lock "billing-export" for 5000 milliseconds
    Then owner "worker-a" should acquire the lock
    When owner "worker-b" releases lock "billing-export"
    Then owner "worker-b" should not release the lock
    And lock "billing-export" should be owned by "worker-a"

  Scenario: A lock can be acquired by another owner after its lease expires
    Given lock "cache-warmup" is free
    When owner "worker-a" tries to acquire lock "cache-warmup" for 200 milliseconds
    Then owner "worker-a" should acquire the lock
    When 350 milliseconds pass
    Then lock "cache-warmup" should be free
    When owner "worker-b" tries to acquire lock "cache-warmup" for 5000 milliseconds
    Then owner "worker-b" should acquire the lock
    And lock "cache-warmup" should be owned by "worker-b"
