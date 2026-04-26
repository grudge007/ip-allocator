import java.net.InetAddress;
import java.util.*;

public class IpAllocator {

    public static String allocateNext(List<String> cidrs, int targetPrefix) {
        long baseStart = ipToLong("10.0.0.0");
        long baseEnd   = ipToLong("10.255.255.255");

        long blockSize = 1L << (32 - targetPrefix);

        List<long[]> ranges = new ArrayList<>();
        for (String cidr : cidrs) {
            ranges.add(cidrToRange(cidr));
        }

        ranges.sort(Comparator.comparingLong(a -> a[0]));

        long prevEnd = baseStart - 1;

        for (long[] range : ranges) {
            long gapStart = prevEnd + 1;
            long gapEnd = range[0] - 1;

            Long candidate = findCandidate(gapStart, gapEnd, blockSize);
            if (candidate != null) {
                return longToIp(candidate) + "/" + targetPrefix;
            }

            prevEnd = Math.max(prevEnd, range[1]);
        }

        Long candidate = findCandidate(prevEnd + 1, baseEnd, blockSize);
        if (candidate != null) {
            return longToIp(candidate) + "/" + targetPrefix;
        }

        throw new RuntimeException("No available block");
    }

    private static Long findCandidate(long gapStart, long gapEnd, long blockSize) {
        if (gapStart > gapEnd) return null;

        long aligned = ((gapStart + blockSize - 1) / blockSize) * blockSize;

        if (aligned + blockSize - 1 <= gapEnd) {
            return aligned;
        }
        return null;
    }

    private static long[] cidrToRange(String cidr) {
        String[] parts = cidr.split("/");
        long ip = ipToLong(parts[0]);
        int prefix = Integer.parseInt(parts[1]);

        long mask = (-1L) << (32 - prefix);
        long start = ip & mask;

        long size = 1L << (32 - prefix);
        long end = start + size - 1;

        return new long[]{start, end};
    }

    private static long ipToLong(String ip) {
        try {
            byte[] bytes = InetAddress.getByName(ip).getAddress();
            return ((long)(bytes[0] & 0xFF) << 24) |
                   ((long)(bytes[1] & 0xFF) << 16) |
                   ((long)(bytes[2] & 0xFF) << 8)  |
                   ((long)(bytes[3] & 0xFF));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String longToIp(long val) {
        return ((val >> 24) & 255) + "." +
               ((val >> 16) & 255) + "." +
               ((val >> 8) & 255) + "." +
               (val & 255);
    }
}
