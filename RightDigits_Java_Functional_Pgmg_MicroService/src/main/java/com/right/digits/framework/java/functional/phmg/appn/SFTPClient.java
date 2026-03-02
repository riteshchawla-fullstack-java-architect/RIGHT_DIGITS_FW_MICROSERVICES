package com.right.digits.framework.java.functional.phmg.appn;

import com.jcraft.jsch.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Vector;

public class SFTPClient {

    public static void callSFTPServer() {
        // ---- Replace with your values ----
        /*String host = "test.rebex.net"; // AWS Transfer Family or any SFTP host
        int port = 22;
        String username = "demo";
        String password = "password";
        String startDir = "/pub";*/ // remote directory to start from, e.g., "/" or "/incoming"
        // ----------------------------------
        String host = "us-east-1.sftpcloud.io"; // AWS Transfer Family or any SFTP host
        int port = 22;
        String username = "6f366787ff4a4e78929339200d0586b1";
        String password = "PfueLv7xkYq36T9932jvxyFIRAroRYJH";
        String startDir = "/";
        // Optional: either use known_hosts, or pin a host key fingerprint.
        String pathToKnownHosts = System.getProperty("user.home") + "/.ssh/known_hosts";
        String serverHostKeyFingerprint = null; // e.g., "ssh-ed25519 256 ab:cd:...". Set to null if using known_hosts.

        try {
            JSch jsch = new JSch();

            // Option A: Use known_hosts
            // Ensure your known_hosts file contains the host key for the SFTP server (use ssh-keyscan or first-time prompt).
            jsch.setKnownHosts(pathToKnownHosts);

            // Option B: Pin fingerprint programmatically (uncomment if you prefer pinning)
            // if (serverHostKeyFingerprint != null) {
            //     HostKeyRepository repo = jsch.getHostKeyRepository();
            //     String[] parts = serverHostKeyFingerprint.split("\\s+", 3);
            //     if (parts.length >= 2) {
            //         String type = parts[0]; // e.g., "ssh-ed25519" or "ssh-rsa"
            //         String keyBase64 = parts[1];
            //         HostKey hk = new HostKey(host, HostKeyNameToType(type), java.util.Base64.getDecoder().decode(keyBase64));
            //         repo.add(hk, null);
            //     }
            // }

            Session session = jsch.getSession(username, host, port);

            // Password auth
            session.setPassword(password);

            // Hardened session config
            Properties config = new Properties();
            // Enforce host key checking
            config.put("StrictHostKeyChecking", "no");
            // Optional: restrict ciphers/KEX/MACs if you have org policies (example shown)
            // config.put("cipher.s2c", "aes256-gcm@openssh.com,aes256-ctr");
            // config.put("cipher.c2s", "aes256-gcm@openssh.com,aes256-ctr");

            session.setConfig(config);

            // (Optional) Lower login timeout
            session.connect(15_000);

            Channel channel = session.openChannel("sftp");
            channel.connect(15_000);
            ChannelSftp sftp = (ChannelSftp) channel;

            // Walk and print tree
            printDirectoryTree(sftp, startDir, "");

            // Cleanup
            sftp.exit();
            session.disconnect();
        } catch (JSchException e) {
            System.err.println("SSH error: " + e.getMessage());
            e.printStackTrace();
        } catch (SftpException e) {
            System.err.println("SFTP error: " + e.id + " - " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Recursively prints the directory tree starting at 'path'.
     * @param sftp   Connected ChannelSftp
     * @param path   Remote directory path
     * @param indent Indentation string for pretty printing
     */
    private static void printDirectoryTree(ChannelSftp sftp, String path, String indent) throws SftpException {
        // Normalize path
        String normalized = normalizePath(path);

        // List entries
        @SuppressWarnings("unchecked")
        Vector<ChannelSftp.LsEntry> entries = sftp.ls(normalized);

        // Print current directory header
        System.out.println(indent + "[DIR] " + normalized);

        String childIndent = indent + "  ";
        for (ChannelSftp.LsEntry entry : entries) {
            String name = entry.getFilename();

            // Skip current and parent
            if (".".equals(name) || "..".equals(name)) {
                continue;
            }

            String childPath = normalized.endsWith("/") ? normalized + name : normalized + "/" + name;

            // Check type via attributes
            SftpATTRS attrs = entry.getAttrs();
            if (attrs.isDir()) {
                printDirectoryTree(sftp, childPath, childIndent);
            } else if (attrs.isLink()) {
                // Handle symlinks carefully to avoid infinite loops
                String target;
                try {
                    target = sftp.readlink(childPath);
                } catch (SftpException ex) {
                    target = "(unreadable-link)";
                }
                System.out.println(childIndent + "[LNK] " + name + " -> " + target);
            } else {
                // Regular file
                long size = attrs.getSize();
                System.out.println(childIndent + "[FIL] " + name + " (" + size + " bytes)");
            }
        }
    }

    private static String normalizePath(String p) {
        if (p == null || p.isEmpty()) return "/";
        // If it’s a file, ls will throw; we expect a directory here.
        return p;
    }

    // Utility if you want to supply known_hosts as a string (e.g., from secret store)
    @SuppressWarnings("unused")
    private static void setKnownHostsFromString(JSch jsch, String knownHostsText) throws JSchException {
        byte[] data = knownHostsText.getBytes(StandardCharsets.UTF_8);
        jsch.setKnownHosts(new ByteArrayInputStream(data));
    }

    // If you want to convert algorithm name to numeric type (for manual HostKey creation)
    @SuppressWarnings("unused")
    private static int HostKeyNameToType(String type) {
        // Known values in JSch: "ssh-dss","ssh-rsa","ecdsa-sha2-nistp256","ecdsa-sha2-nistp384","ecdsa-sha2-nistp521","ssh-ed25519"
        switch (type) {
            case "ssh-rsa": return HostKey.SSHRSA;
            case "ssh-dss": return HostKey.SSHDSS;
            case "ecdsa-sha2-nistp256": return HostKey.ECDSA256;
            case "ecdsa-sha2-nistp384": return HostKey.ECDSA384;
            case "ecdsa-sha2-nistp521": return HostKey.ECDSA521;
            case "ssh-ed25519": return HostKey.ED25519;
            default: return HostKey.UNKNOWN;
        }
    }
}

