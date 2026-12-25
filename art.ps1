Add-Type -AssemblyName System.Drawing
foreach($w in 640,360){
$b=[Drawing.Bitmap]::new($w,360);$g=[Drawing.Graphics]::FromImage($b);$g.SmoothingMode='AntiAlias';$g.TextRenderingHint='AntiAliasGridFit'
$g.Clear([Drawing.Color]::FromArgb(12,25,42))
$mint=[Drawing.SolidBrush]::new([Drawing.Color]::FromArgb(98,238,212))
if($w -eq 640){$g.TranslateTransform(45,99);$g.ScaleTransform(0.45,0.45)}
$pen=[Drawing.Pen]::new($mint,22)
$g.DrawEllipse($pen,40,40,280,280);$g.FillPolygon($mint,[Drawing.Point[]]@([Drawing.Point]::new(145,103),[Drawing.Point]::new(145,257),[Drawing.Point]::new(265,180)))
$n='icon'
if($w -eq 640){$n='banner';$g.ResetTransform();$g.DrawString('Просто',[Drawing.Font]::new('Segoe UI',51,[Drawing.FontStyle]::Bold),[Drawing.Brushes]::White,210,130);$g.DrawString('ТВ',[Drawing.Font]::new('Segoe UI',51,[Drawing.FontStyle]::Bold),$mint,486,130)}
$b.Save("$pwd/res/drawable-nodpi/$n.png",[Drawing.Imaging.ImageFormat]::Png);$g.Dispose();$b.Dispose()
}

