# CI/CD practice

A tiny Spring Boot app. The app is finished: the pipeline is what you build.

| Already done | You build |
|---|---|
| `GET /hello` returns a message and the app version | Image publishing |
| `GET /actuator/health` returns `UP` | Security scanning |
| Unit tests, `Dockerfile` | Deploy, approval, smoke test |
| `.github/workflows/ci.yml` runs the tests | Releases and rollback |

**CI** (continuous integration): every change is built and tested automatically.
**CD** (continuous delivery): every change that passes can be released by the same automated path.

Do the levels in order, one pull request per level from level 2 on. Try each task before opening the hint.

## Run it locally

You only need Docker Desktop.

```powershell
docker build -t cicd-practice .
```

```powershell
docker run --rm -p 8080:8080 -e APP_VERSION=local cicd-practice
```

Open <http://localhost:8080/hello>. To run the tests too, install JDK 25 and use `.\mvnw.cmd verify`.

## Level 0: Put it on GitHub

1. Create an empty **public** repository on GitHub, with no README. On the free plan, branch protection and deployment approvals need a public repository.
2. In this folder, run these one at a time:

```powershell
git init
git add .
git update-index --chmod=+x mvnw
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/YOUR-NAME/cicd-practice.git
git push -u origin main
```

`git update-index` matters: Windows does not record that `mvnw` is executable, and the Linux runner then fails with `Permission denied`.

**Done when:** the repository's **Actions** tab shows a green CI run.

## Level 1: Read the pipeline, then break it

1. Open `ci.yml` and say what each line does: trigger, job, runner, step, action.
2. Open the green run and match each log section to a line in the file.
3. Change the expected message in `HelloControllerTests.java`, push, and find the failing assertion in the log.
4. Fix it and push again.

**Done when:** you have one red run and can explain why it failed from the log alone.

## Level 2: Make CI a gate

1. In **Settings > Rules > Rulesets**, protect `main`: require a pull request and require the `test` check. Leave required approvals at 0, because you cannot approve your own pull request.
2. Open a pull request with a broken test and try to merge it.

**Done when:** GitHub blocks the merge while the test is red and allows it once green.

## Level 3: Faster runs, better feedback

1. Upload the test reports in `target/surefire-reports/` as an artifact, even when tests fail.
2. Cancel an older run when you push again to the same pull request.
3. Compare the time of a run with a Maven cache hit and one without.

<details><summary>Hint</summary>

Look up `actions/upload-artifact`, `if: always()`, and `concurrency` with `cancel-in-progress`.
</details>

**Done when:** you can download the report of a failed run.

## Level 4: Publish a Docker image

1. Add an `image` job that runs only after `test` passes, and only on `main`.
2. Build the Docker image and push it to GitHub Container Registry (`ghcr.io`).
3. Tag it with the commit SHA. Do not rely on `latest`: it does not tell you what is running.

<details><summary>Hint</summary>

Use `needs: test`, an `if:` on `github.ref`, `docker/login-action`, `docker/metadata-action` and `docker/build-push-action`. Log in with the built-in `GITHUB_TOKEN`; the job needs `permissions: contents: read` and `packages: write`. Never put a password in the YAML.
</details>

**Done when:** the image is listed under **Packages**, and a pull request does not publish one.

## Level 5: Security checks

1. Scan the image for known vulnerabilities, and fail on `CRITICAL` ones that have a fix.
2. Add Dependabot for `maven`, `github-actions` and `docker`.
3. Pin third-party actions to a full commit SHA. A tag can be moved to different code; a SHA cannot.

<details><summary>Hint</summary>

Look up `aquasecurity/trivy-action` (`severity`, `ignore-unfixed`, `exit-code`) and `.github/dependabot.yml`.
</details>

**Done when:** Dependabot is active, and you have seen the scan fail the build once. Lower the severity threshold if nothing critical is found.

## Level 6: Deploy

Start with a simulated deployment, where the runner plays the server. The container disappears when the job ends, but the steps are the real ones.

1. Add a `deploy` job after `image`, using an environment named `production`.
2. In **Settings > Environments**, add yourself as a required reviewer.
3. In the job: pull the image **by SHA**, run it with `APP_VERSION` set to that SHA, and wait until `/actuator/health` answers.
4. Check that `/hello` returns the version you deployed.

Deploy the image from level 4. Do not rebuild it: what you tested must be what you ship.

<details><summary>Hint</summary>

Look up `environment:`, `docker run -d -p 8080:8080`, and `curl --fail --retry 10 --retry-all-errors --retry-delay 3`. Print `docker logs` with `if: failure()`.
</details>

**Done when:** the pipeline waits for your approval, and a container that fails to start turns the job red.

**Then make it real:** replace `docker run` with a deploy to a cloud host or server you choose. Keep credentials in the environment's secrets. Do not attach a self-hosted runner on your own PC to a public repository: a stranger's pull request could run code on it.

## Level 7: Release and roll back

1. Publish a `1.0.0` image when you push the Git tag `v1.0.0`.
2. Add a manual workflow that takes an image tag as input and deploys it.
3. Release `v1.1.0` with a visible change, then roll back to `1.0.0`.

<details><summary>Hint</summary>

Look up `on: push: tags`, the `type=semver` rule of `docker/metadata-action`, and `workflow_dispatch` `inputs`. Pass the input through `env:`, not straight into a `run:` script, to avoid script injection. Move the shared deploy steps into a reusable workflow (`workflow_call`).
</details>

**Done when:** you roll back without changing code or rebuilding, and `/hello` in the smoke test shows `1.0.0`.

## Check yourself

Explain these without looking them up:

- Why is the image built once and promoted, not rebuilt for each environment?
- What can a job with `packages: write` do that one without it cannot?
- A deploy passed but the app is broken. What do you do first, and which check was missing?
- How does continuous *delivery* differ from continuous *deployment*? Which one did you build in level 6?
