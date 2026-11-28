# Audit manifest of session_20261121b

Written by the Superuser++ server at close. One row per call of the session, refused calls
included. Content is never recorded: paths, sizes and digests are.

| | |
| --- | --- |
| Session | `717c5725-1296-4f27-b656-e4f6f52f73a5` |
| User | bentzn |
| Write motherspace | utility_guis/markdown-viewer |
| Read scope | utility_guis/markdown-viewer |
| Base commit | `dd49c3c94aee915dbf14a8f873743651c6ee81a7` |
| Calls | 44 |

| Time (UTC) | Tool | Outcome | Bytes | ms | sha256 of the result | Path(s) |
| --- | --- | --- | --- | --- | --- | --- |
| 2026-11-21T21:18:44Z | start_session | ok | 1058 | 76 | `ab5ce96fb211a4c3f195e42c98789deaf7eff8c18ab4013628abb0da29c95d07` |  |
| 2026-11-21T21:18:47Z | read | ok | 9954 | 53 | `674475e0d056d58ef59332971f1c6be6e81fbb1bf2711d6264d26e691cd2feaf` | utility_guis/markdown-viewer/markdown-viewer/AGENTS.md |
| 2026-11-21T21:18:47Z | read | ok | 4553 | 44 | `e73e67219919bbb8384df920a3f1d9d72e60fd1bbc84c6e4873734017e58a3fb` | GENERAL.md |
| 2026-11-21T21:18:56Z | stat | not_found | 127 | 0 | `58395177cf088efbf17d5565348aa1714be53a09feda1f908b186b6651446ef0` |  |
| 2026-11-21T21:18:57Z | stat | not_found | 125 | 52 | `f2de6858e025d67c321c4ec89b34837cb8a733c32eb1e2d275d96e72656a392b` |  |
| 2026-11-21T21:19:04Z | apply | awaits_approval | 652 | 51 | `5e6c017614c2d1ed7a0a3a14ffddd1b5c8a98fd204f4506ad336dfc2a24adcea` |  |
| 2026-11-21T21:20:01Z | proposal | rejected | 0 | 0 | `-` | proposal 5b899f92-1c78-4a06-9e8a-7e6e3e32527c was not applied: test |
| 2026-11-21T21:20:33Z | apply | awaits_approval | 652 | 69 | `f09b5de5a78fc344b040b09ba1f8362f139acbaf4d8003221f33f4d22959d22e` |  |
| 2026-11-21T21:20:47Z | proposal | approved | 0 | 0 | `-` | proposal 907e0782-8aeb-420a-b82a-13ee029cfb63 committed as f43858fa1a7729bbbd240fa9c666f146fcdf519d: utility_guis/markdown-viewer/markdown-viewer/gates/proxy-check.sh utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:21:11Z | run | ok | 166 | 80 | `2d771931f5e7c45fc4a79a2104ba238bbebe8ea822a82538a2819d79b614befc` |  |
| 2026-11-21T21:21:14Z | job | ok | 370 | 1 | `00c31cb2ac7c9342cc133c56374c65e4a491b408d20754871f793a898498380b` |  |
| 2026-11-21T21:23:01Z | read | ok | 451 | 1 | `9139208159feaa9df5184d94c8462abe8d939256f640507ac2e34917920c945f` | utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:23:05Z | apply | awaits_approval | 586 | 58 | `75acdd4213e55ec8219ed90544581040362247a01acd9f4d92a8502952c6dd4e` |  |
| 2026-11-21T21:23:09Z | apply | awaits_approval | 586 | 55 | `261e3d75b6bc9f767a6e5536ceab705544f30c1bc1ed7b9859aee014958b0a55` |  |
| 2026-11-21T21:23:35Z | proposal | approved | 0 | 0 | `-` | proposal 7b5170e1-378b-40aa-8cb4-8dbe907f784e committed as 6aeca0091003ad1f3d32834d88ba1eff7a840ecf: utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:24:07Z | stat | ok | 208 | 1 | `35db7db85be26ae2d7cf60982cee3a3c01bdd22788e3ef703404620a22f24915` | utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:24:07Z | stat | not_found | 137 | 71 | `5b6e6457cbdc6b554eb2a6878dd18805ee74a0bbda4b1d62e34ebe0051949aed` |  |
| 2026-11-21T21:24:10Z | apply | invalid_gate | 144 | 3 | `426ea03c0c88f4f076f29d50c2720e271a207b1dfcd6f1eb6f70e9fe0ac4a422` |  |
| 2026-11-21T21:24:13Z | apply | instruction_file_missing | 351 | 3 | `2a7d1e2af9549269b668a8ebb91096b23d7b1338d17642527911ffdf41e09173` |  |
| 2026-11-21T21:25:00Z | read | ok | 1097 | 1 | `388cd4ca36d50630e3d8146198f38c0085907ea0682457f4d184f73514ed6e3a` | utility_guis/markdown-viewer/markdown-viewer/gates/gate.sh |
| 2026-11-21T21:25:00Z | read | ok | 451 | 47 | `74de348a7fa93019cb506b2e72fd6a4166b45e4d16590949ee3c30304aeb1b60` | utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:25:00Z | list | ok | 278 | 69 | `1a3847055124c5523f3954d29b838b402af2072da3a634e7ee9df7743679c8ca` | utility_guis/markdown-viewer/markdown-viewer/gates |
| 2026-11-21T21:25:07Z | apply | awaits_approval | 581 | 44 | `5f447e0299352c81780388a72418020759aba75b20a3e5421a6e87037ab03675` |  |
| 2026-11-21T21:25:26Z | proposal | approved | 0 | 0 | `-` | proposal 5a5ef3e0-3161-4430-ab0d-d1eaf5271c86 committed as 37207651da4b4d931891a4e6702c3749ce1ddf18: utility_guis/markdown-viewer/markdown-viewer/gates/gate.sh |
| 2026-11-21T21:25:54Z | apply | ok | 223 | 64 | `56a755559b676f1dd96e8cf40cc3a71ae182ed28cdeff7aaf473ac05a41415f1` | utility_guis/markdown-viewer/markdown-viewer/scratch-move/a.txt |
| 2026-11-21T21:25:57Z | apply | ok | 295 | 79 | `56d867706e2aabf1e9b324c98170e1bbbf682d1440710562c87ae1fa8e4c5250` | utility_guis/markdown-viewer/markdown-viewer/scratch-move/a.txt utility_guis/markdown-viewer/markdown-viewer/scratch-move/b.txt |
| 2026-11-21T21:26:01Z | apply | ok | 223 | 59 | `0d026307dc6cc5d5230ffa29920e4932582bc9d6c23f4e2f2e16e185fb90fb81` | utility_guis/markdown-viewer/markdown-viewer/scratch-move/c.txt |
| 2026-11-21T21:26:04Z | apply | path_exists | 244 | 3 | `80d22ee26823adf46e67118a38064465ffccad224095213cd6120f61c7608077` |  |
| 2026-11-21T21:26:08Z | apply | ok | 238 | 78 | `db5f6725ea99d852148541ca19cea7a6ba41324c1d07c06e3f5a097bb63deb84` | utility_guis/markdown-viewer/markdown-viewer/scratch-move/b.txt utility_guis/markdown-viewer/markdown-viewer/scratch-move/c.txt |
| 2026-11-21T21:27:50Z | read | ok | 9944 | 1 | `00a93a1f7dce646ac19de220adf5a6fd5be53c86f9ba7ff273e82df358d095f7` | utility_guis/markdown-viewer/markdown-viewer/AGENTS.md |
| 2026-11-21T21:28:15Z | stat | ok | 210 | 1 | `8e981c95b0e62a9237c2e3e1c3c0d6890f3c85cef53cda62de4de4340acb59bb` | utility_guis/markdown-viewer/markdown-viewer/gates/proxy-check.sh |
| 2026-11-21T21:28:15Z | read | ok | 451 | 74 | `74de348a7fa93019cb506b2e72fd6a4166b45e4d16590949ee3c30304aeb1b60` | utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:28:20Z | apply | awaits_approval | 652 | 59 | `4c4f6a5de29a0d4e59a4de28fe5274215f295a8227582fded8d8c52c682ddba1` |  |
| 2026-11-21T21:28:33Z | proposal | approved | 0 | 0 | `-` | proposal e8c7e716-f385-4d78-be50-b8dc3755e458 committed as 6caf6b87f41f26fc1e6c0ea2b71867a3f092e410: utility_guis/markdown-viewer/markdown-viewer/gates/proxy-check.sh utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:28:51Z | read | ok | 404 | 1 | `789a2bf803b62b79d18583eca359b9175345b0fbe7b74fa67ac3d5bcde81476a` | utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:28:56Z | apply | awaits_approval | 586 | 53 | `8ed4e063ec46c64520c07c9ac9e3bc2759eaede60051cb1c286caee067bd73ad` |  |
| 2026-11-21T21:29:31Z | stat | not_found | 127 | 0 | `58395177cf088efbf17d5565348aa1714be53a09feda1f908b186b6651446ef0` |  |
| 2026-11-21T21:29:31Z | stat | ok | 204 | 1 | `79d03782c4f5e1457df9dce06549cc139730664d9cbc71c3736e71006384c864` | utility_guis/markdown-viewer/markdown-viewer/gates/gate.sh |
| 2026-11-21T21:29:31Z | session_log | ok | 3639 | 8 | `33b83f6f8f7f03b6b0f5e5761a4da1247b16f846a2a0952fa0c5d476837a4b58` |  |
| 2026-11-21T21:29:31Z | stat | ok | 208 | 0 | `01584bbe32428125528a2fb1bd7c86c22210805e142a1767d35fa2f7ceb00a08` | utility_guis/markdown-viewer/markdown-viewer/.superuserpp/gates |
| 2026-11-21T21:29:39Z | run | ok | 161 | 75 | `63e2fbac6a547d6235d669d874c39028a9dacb6a896871a94ea61955ed07ab81` |  |
| 2026-11-21T21:30:03Z | job | ok | 3906 | 0 | `0bce554d19807239159f7d50ba94f5f16a26bd62d44764fbfbaac9e8a62389b3` |  |
| 2026-11-21T21:30:06Z | run | ok | 160 | 101 | `52316cb777c11ca36f378924b6eeddd62b95a5872e35fb3616628d90f231cc69` |  |
| 2026-11-21T21:30:25Z | job | ok | 1686 | 0 | `5d194eb3a00163e42eb606e620d45f66792c82eb1a5a524f265e796e43057902` |  |
