export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const rangeHeader = request.headers.get("Range");

    const cleanHeaders = new Headers(request.headers);
    cleanHeaders.delete("Range");
    const assetReq = new Request(url.toString(), {
      method: request.method === "HEAD" ? "GET" : request.method,
      headers: cleanHeaders
    });

    const res = await env.ASSETS.fetch(assetReq);
    if (!res.ok) return res;

    const outHeaders = new Headers(res.headers);
    outHeaders.set("Accept-Ranges", "bytes");

    if (request.method === "HEAD") {
      const buf = await res.arrayBuffer();
      outHeaders.set("Content-Length", String(buf.byteLength));
      return new Response(null, { status: 200, headers: outHeaders });
    }

    if (rangeHeader && rangeHeader.startsWith("bytes=")) {
      const buf = await res.arrayBuffer();
      const total = buf.byteLength;
      const [startStr, endStr] = rangeHeader.replace("bytes=", "").split("-");
      const start = parseInt(startStr, 10);
      const end = endStr ? Math.min(parseInt(endStr, 10), total - 1) : total - 1;

      if (isNaN(start) || start >= total || start > end) {
        return new Response(null, {
          status: 416,
          headers: { "Content-Range": `bytes */${total}` }
        });
      }

      const slice = buf.slice(start, end + 1);
      outHeaders.set("Content-Range", `bytes ${start}-${end}/${total}`);
      outHeaders.set("Content-Length", String(slice.byteLength));
      return new Response(slice, { status: 206, headers: outHeaders });
    }

    return new Response(res.body, { status: res.status, headers: outHeaders });
  }
};
