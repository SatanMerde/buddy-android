// Loaded before FS-CLI in Buddy's Linux (node --import). Sends its requests for api.francestudent.org to Buddy's relay,
// which adds the user's session key: the key never enters Linux. FS_SESSION_TOKEN holds Buddy's local token instead.
import http from 'node:http';
import https from 'node:https';
import { syncBuiltinESMExports } from 'node:module';

const HOST = 'api.francestudent.org';

if (process.env.FS_RELAY) {
  const relay = new URL(process.env.FS_RELAY);
  delete process.env.FS_RELAY; // not for Claude Code or the commands it runs
  const base = relay.pathname.replace(/\/+$/, '');

  const realRequest = https.request;
  const realGet = https.get;
  const ours = o => o && typeof o === 'object' && !(o instanceof URL) && (o.hostname || o.host) === HOST;
  const toRelay = (o, cb) => http.request(
    { ...o, protocol: 'http:', hostname: relay.hostname, host: relay.hostname, port: relay.port, path: base + o.path, agent: undefined }, cb);

  https.request = function (o, ...rest) {
    return ours(o) ? toRelay(o, ...rest) : realRequest.call(this, o, ...rest);
  };
  https.get = function (o, ...rest) {
    if (!ours(o)) return realGet.call(this, o, ...rest);
    const req = toRelay(o, ...rest);
    req.end();
    return req;
  };
  syncBuiltinESMExports();

  const realFetch = globalThis.fetch;
  globalThis.fetch = (input, init) => {
    const url = typeof input === 'string' || input instanceof URL ? String(input) : null;
    return url?.startsWith(`https://${HOST}/`)
      ? realFetch(relay.origin + base + url.slice(`https://${HOST}`.length), init)
      : realFetch(input, init);
  };
}
