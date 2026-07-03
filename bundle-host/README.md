# Bundle host — local nginx test, then internet + Basic auth

End-to-end check that the app **downloads bundles and joins them** (grows the learning set
with no rebuild), and that **version-gating** holds (a bundle for a newer app downloads but
stays hidden until the app updates).

## 1. Generate fish (dummy) bundles
```
./make-fish.sh          # -> public/bundles/{fish-set-a.json,fish-set-b.json,index.json}
```

## 2. Serve locally with nginx (no auth)
```
sudo cp nginx-dansk-bundles.conf /etc/nginx/conf.d/dansk-bundles.conf
chmod o+x /home /home/eostapets /home/eostapets/Projects /home/eostapets/Projects/dansk-app
chmod -R o+rX public
sudo nginx -t && sudo systemctl reload nginx
curl -s http://localhost:8088/bundles/index.json | head
```
(`public/` is writable by me, so I can drop more fish bundles and you just `make-fish.sh` again.)

## 3. Sync from the app + verify join
```
java -cp build/libs/dansk-app.jar SyncMainKt http://localhost:8088
```
Expect: `+ fish-set-a` and `+ fish-set-b` downloaded into `~/.dansk-app/content/`, then
`N items available, 1 locked behind a newer app` — fish-set-b's item is gated (minAppVersion
0.2.0 > app 0.1.0) and stays hidden until the app version bumps. Re-running shows them
"up-to-date" (sha256 match).

## 4. Internet + Basic auth (phase 2)
- Put `public/` behind the same nginx on a public host over HTTPS.
- `htpasswd -bc /etc/nginx/dansk.htpasswd familyuser <password>` and uncomment the
  `auth_basic` block in the nginx conf.
- App: `SyncMainKt https://bundles.<host> familyuser <password>` (or DANSK_BUNDLE_URL/USER/PASS).

## 5. Real (encrypted) bundles
Replace the plaintext fish `.json` with encrypted `.pack` built by PackBuilder
(`PackBuilderKt <dir> <out.pack> <password>`); list them in index.json with `"file":"x.pack"`.
The sync routes `.pack` to `~/.dansk-app/` and ItemLoader decrypts with the family `DANSK_KEY`.
