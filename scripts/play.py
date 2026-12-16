"""Google Play: загрузка на internal или ручное продвижение проверенного кода."""
import json
import os
import sys
from google.oauth2.service_account import Credentials
from googleapiclient.discovery import build
from googleapiclient.http import MediaFileUpload

credentials = Credentials.from_service_account_info(
    json.loads(os.environ["PLAY_JSON"]),
    scopes=["https://www.googleapis.com/auth/androidpublisher"])
api = build("androidpublisher", "v3", credentials=credentials).edits()
package = "kz.tenge.lab8"
edit = api.insert(packageName=package, body={}).execute()
params = dict(packageName=package, editId=edit["id"])
track = sys.argv[1]
if track == "internal":
    bundle = MediaFileUpload("app/build/outputs/bundle/release/app-release.aab",
                             mimetype="application/octet-stream", resumable=True)
    code = api.bundles().upload(**params, media_body=bundle).execute()["versionCode"]
    release = {"versionCodes": [str(code)], "status": "completed"}
elif track == "production":
    code = str(int(os.environ["CODE"]))
    internal = api.tracks().get(**params, track="internal").execute()
    if not any(code in r["versionCodes"] and r["status"] == "completed"
               for r in internal.get("releases", [])):
        raise ValueError("Version not in internal testing")
    current = api.tracks().get(**params, track=track).execute().get("releases", [])
    if not current or any(r["status"] != "completed" for r in current):
        raise ValueError("Requires a completed first release and no active rollout")
    if int(code) <= max(int(n) for r in current for n in r["versionCodes"]):
        raise ValueError("Increase versionCode")
    release = {"versionCodes": [code], "status": "inProgress", "userFraction": 0.01}
else:
    raise ValueError("Unknown track")
api.tracks().update(**params, track=track, body={"releases": [release]}).execute()
api.commit(**params).execute()
print(track, code)
