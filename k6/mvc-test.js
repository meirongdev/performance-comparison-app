import http from 'k6/http';
import { check } from 'k6';

export const options = {
  stages: [
    { duration: '10s', target: 100 },   // ramp-up to 100 VUs
    { duration: '30s', target: 100 },   // sustain
    { duration: '10s', target: 200 },   // ramp-up to 200 VUs
    { duration: '30s', target: 200 },   // sustain
    { duration: '10s', target: 300 },    // ramp-up to 300 VUs
    { duration: '30s', target: 300 },   // sustain
    { duration: '10s', target: 0 },    // ramp-down
  ],
  thresholds: {
    'http_req_duration': ['p(95)<1200'], // 95% 请求小于 1200ms
  },
};

export default function () {
  const res = http.get('http://localhost:8081/mvc?query=test'); // 修改端口/路径进行比较
  check(res, { 'status 200': (r) => r.status === 200 });
}
