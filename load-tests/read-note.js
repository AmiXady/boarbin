import http from 'k6/http';
import { check } from 'k6';

const BASE_URL = 'http://host.docker.internal:8080';
const SLUG = __ENV.SLUG;

export const options = {
    scenarios: {
        read_note: {
            executor: 'constant-arrival-rate',
            rate: Number(__ENV.RPS || 10),
            timeUnit: '1s',
            duration: '1m',
            preAllocatedVUs: 10,
            maxVUs: 50,
        },
    },
    summaryTrendStats: [
        'avg',
        'min',
        'med',
        'max',
        'p(95)',
        'p(99)',
    ],
};

export default function () {
    const response = http.get(
        `${BASE_URL}/api/v1/notes/${SLUG}`
    );

    check(response, {
        'status is 200': (r) => r.status === 200,
    });
}