import axios from "axios";

export function axiosApiNewInstance(tenant) {
    return axios.create({
        baseURL: process.env.QUARKUS_BASEURL ?? "",
        headers: {
            "Content-Type": "application/json",
            "X-Tenant": tenant,
            "view": "select"
        },
    });
}