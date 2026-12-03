<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['user_id']) && isset($_POST['nama']) && isset($_POST['sks'])
        && isset($_POST['jumlah_pertemuan']) && isset($_POST['target_nisbi'])
        && isset($_POST['batas_lemah']) && isset($_POST['batas_aman'])
        && isset($_POST['template'])) {

        $user_id          = (int) $_POST['user_id'];
        $nama             = $_POST['nama'];
        $sks              = (int) $_POST['sks'];
        $jumlah_pertemuan = (int) $_POST['jumlah_pertemuan'];
        $target_nisbi     = $_POST['target_nisbi'];
        $batas_lemah      = (int) $_POST['batas_lemah'];
        $batas_aman       = (int) $_POST['batas_aman'];
        $template         = (int) $_POST['template'];

        if ($nama == "") {
            echo json_encode(array("result" => "ERROR", "message" => "Nama matkul wajib diisi"));
            die();
        }
        if ($batas_lemah <= 0 || $batas_lemah >= $batas_aman || $batas_aman > 100) {
            echo json_encode(array("result" => "ERROR", "message" => "Batas harus: 0 < batas lemah < batas aman <= 100"));
            die();
        }
        if ($jumlah_pertemuan < 1 || $jumlah_pertemuan > 30) {
            echo json_encode(array("result" => "ERROR", "message" => "Jumlah pertemuan harus 1 sampai 30"));
            die();
        }

        try {
            $sql  = "INSERT INTO courses(user_id, nama, sks, jumlah_pertemuan, target_nisbi, batas_lemah, batas_aman)
                     VALUES(?, ?, ?, ?, ?, ?, ?)";
            $stmt = $c->prepare($sql);
            
            $stmt->bind_param("isiisii", $user_id, $nama, $sks, $jumlah_pertemuan,
                              $target_nisbi, $batas_lemah, $batas_aman);
            $stmt->execute();

            $stmt2 = $c->prepare("SELECT LAST_INSERT_ID() AS id");
            $stmt2->execute();
            $result2   = $stmt2->get_result();
            $row       = $result2->fetch_assoc();
            $course_id = (int) $row['id'];

            if ($template == 1) {
                $sql3  = "INSERT INTO grade_groups(course_id, nama, bobot) VALUES(?, ?, ?)";
                $stmt3 = $c->prepare($sql3);
                $nama_kelompok  = "NTS";
                $bobot_kelompok = 50;
                $stmt3->bind_param("isi", $course_id, $nama_kelompok, $bobot_kelompok);
                $stmt3->execute();       

                $nama_kelompok = "NAS";     
                $stmt3->execute();
            }

            echo json_encode(array("result" => "SUCCESS", "course_id" => $course_id));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal menambah matkul"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Parameter matkul belum lengkap"));
    }
?>