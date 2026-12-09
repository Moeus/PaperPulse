import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = { vus: 10, duration: '30s', thresholds: { http_req_failed: ['rate<0.01'], http_req_duration: ['p(95)<1000'] } };
const base = __ENV.BASE_URL || 'http://localhost:3000';
const paperId = __ENV.PAPER_ID;
export default function () {
  const feed = http.get(`${base}/api/v1/papers?size=20`);
  check(feed, { 'feed 200': r => r.status === 200 });
  if (paperId) {
    const detail = http.get(`${base}/api/v1/papers/${paperId}`);
    check(detail, { 'detail 200': r => r.status === 200 });
  }
  sleep(1);
}
