import requests
import sys
import json
from urllib.parse import urlencode

def register_client(initial_url: str, client_name: str):
    # Step 1: call MCP server to get WWW-Authenticate header
    resp = requests.post(initial_url, allow_redirects=False)
    if "www-authenticate" not in resp.headers:
        raise RuntimeError("No WWW-Authenticate header in response")
    www_auth = resp.headers["www-authenticate"]
    # Example: Bearer realm="...", resource="https://.../.well-known/oauth-protected-resource"
    resource_url = None
    for part in www_auth.split(","):
        if "resource=" in part:
            resource_url = part.split("=", 1)[1].strip('" ')
        if "resource_metadata=" in part:
            resource_url = part.split("=", 1)[1].strip('" ')
    if not resource_url:
        raise RuntimeError("Resource URL not found in WWW-Authenticate header")

    print(f"[Step1] Resource URL: {resource_url}")

    # Step 2: fetch OAuth protected resource metadata
    well_known = requests.get(resource_url).json()
    if well_known["authorization_endpoint"]:
        oidc_config = well_known
    else:
        auth_server = well_known["authorization_servers"][0]
        print(f"[Step2] Authorization server: {auth_server}")
        # Step 3: fetch OpenID configuration
        oidc_config = requests.get(f"{auth_server}/.well-known/openid-configuration").json()

    registration_endpoint = oidc_config["registration_endpoint"]
    authorization_endpoint = oidc_config["authorization_endpoint"]

    print(f"[Step3] Registration endpoint: {registration_endpoint}")
    print(f"[Step3] Authorization endpoint: {authorization_endpoint}")

    # Step 4: register a client dynamically
    payload = {
        "client_name": client_name,
        "redirect_uris": ["https://localhost/callback"],
        "grant_types": ["authorization_code"],
        "response_types": ["code"],
        "token_endpoint_auth_method": "client_secret_basic",
        "scope": "openid profile email"
    }
    headers = {"Content-Type": "application/json"}
    reg_resp = requests.post(registration_endpoint, headers=headers, json=payload)
    reg_resp.raise_for_status()
    reg_data = reg_resp.json()

    client_id = reg_data["client_id"]
    client_secret = reg_data.get("client_secret")
    redirect_uri = reg_data["redirect_uris"][0]
    scope = reg_data["scope"]

    print(f"[Step4] Client registered: {client_id}")

    # Step 5: build authorization URL
    auth_params = {
        "response_type": "code",
        "client_id": client_id,
        "redirect_uri": redirect_uri,
        "scope": scope.replace(" ", "+")
    }
    authorization_url = f"{authorization_endpoint}?{urlencode(auth_params)}"

    return client_secret, authorization_url


if __name__ == "__main__":
    if len(sys.argv) != 3:
        print(f"Usage: {sys.argv[0]} <initial_url> <client_name>")
        sys.exit(1)

    initial_url = sys.argv[1]
    client_name = sys.argv[2]

    client_secret, authorization_url = register_client(initial_url, client_name)

    print("\n=== RESULT ===")
    print(f"Client Secret: {client_secret}")
    print(f"Authorization URL: {authorization_url}")