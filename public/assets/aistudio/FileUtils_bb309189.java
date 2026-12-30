package unluac.util;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.CoderResult;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class FileUtils {
    private FileUtils() {
    }

    public static InputStream createSmartTextFileReader(File file) throws IOException {
        BufferedInputStream bufferedInputStream = new BufferedInputStream(new FileInputStream(file));
        byte[] bArr = new byte[2];
        bufferedInputStream.mark(2);
        int i = 0;
        do {
            int i2 = bufferedInputStream.read(bArr, i, 2 - i);
            if (i2 == -1) {
                break;
            }
            i += i2;
        } while (i < 2);
        byte b = bArr[0];
        if (b == -1 && bArr[1] == -2) {
            return readerToUTF8Stream(new InputStreamReader(bufferedInputStream, "UTF-16LE"));
        }
        if (b == -2 && bArr[1] == -1) {
            return readerToUTF8Stream(new InputStreamReader(bufferedInputStream, "UTF-16BE"));
        }
        bufferedInputStream.reset();
        return bufferedInputStream;
    }

    public static InputStream readerToUTF8Stream(final Reader reader) {
        final CharsetEncoder charsetEncoderNewEncoder = Charset.forName("UTF-8").newEncoder();
        final CharBuffer charBufferAllocate = CharBuffer.allocate(2);
        final ByteBuffer byteBufferAllocate = ByteBuffer.allocate(8);
        return new InputStream() { // from class: unluac.util.FileUtils.1
            @Override // java.io.InputStream
            public int read() throws IOException {
                int i;
                if (byteBufferAllocate.position() < byteBufferAllocate.limit()) {
                    return byteBufferAllocate.get() & 255;
                }
                int i2 = reader.read();
                if (i2 <= 127) {
                    return i2;
                }
                char c = (char) i2;
                charBufferAllocate.put(c);
                if (Character.isSurrogate(c) && (i = reader.read()) >= 0) {
                    charBufferAllocate.put((char) i);
                }
                ByteBuffer byteBuffer = byteBufferAllocate;
                charsetEncoderNewEncoder.reset();
                CoderResult coderResultEncode = charsetEncoderNewEncoder.encode(charBufferAllocate, byteBufferAllocate, true);
                if (coderResultEncode.isError() || coderResultEncode.isOverflow()) {
                    throw new IllegalStateException(coderResultEncode.toString());
                }
                ByteBuffer byteBuffer2 = byteBufferAllocate;
                return read();
            }
        };
    }
}
