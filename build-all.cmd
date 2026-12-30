@echo off
rem Genere le jar de chaque service (tests compris). Necessite un JDK 21.
cd /d "%~dp0Backend"
for /d %%S in (*) do if exist "%%S\pom.xml" (
  echo === %%S ===
  pushd "%%S"
  call mvnw.cmd -B -q clean package || (popd & echo ECHEC : %%S & exit /b 1)
  popd
)
echo Tous les jars sont prets.
