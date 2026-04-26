# ip-allocator

Lightweight Java library for allocating non-overlapping CIDR blocks from a private IP range.

##  Features

- Allocate next available CIDR block (e.g. /23)
- Handles overlapping prevention automatically
- Works with existing CIDR ranges
- Simple API, no external dependencies

---

##  Installation

Add dependency from Maven Central:

```xml
<dependency>
    <groupId>io.github.grudge007</groupId>
    <artifactId>ip-allocator</artifactId>
    <version>1.0.0</version>
</dependency>
````

---

##  Usage

```java
import io.github.grudge007.ipam.IpAllocator;

import java.util.List;

public class Example {
    public static void main(String[] args) {

        List<String> existing = List.of(
            "10.0.0.0/23",
            "10.0.4.0/22",
            "192.168.0.0/16"
        );

        String next = IpAllocator.allocateNext(existing, 23);

        System.out.println("Allocated: " + next);
    }
}
```

---

##  How it works

* Converts CIDR blocks into numeric ranges
* Sorts existing allocations
* Finds gaps between ranges
* Ensures alignment for requested prefix
* Returns first valid non-overlapping block

---

##  Notes

* Currently operates within `10.0.0.0/8`
* Input CIDRs are assumed to be valid and non-overlapping
* Supports IPv4 only

---

##  Example Output

```
Allocated: 10.0.2.0/23
```

---

##  Limitations

* No IPv6 support
* No persistence layer (you manage storage)
* Assumes pre-validated input

---

##  Future Improvements

* Configurable base CIDR
* IPv6 support
* Better error handling
* Performance optimizations for large datasets

---

##  License

MIT License

---

##  Author

GitHub: [https://github.com/grudge007](https://github.com/grudge007)
